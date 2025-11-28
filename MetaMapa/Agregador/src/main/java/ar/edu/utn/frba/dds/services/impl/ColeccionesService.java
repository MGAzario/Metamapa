package ar.edu.utn.frba.dds.services.impl;

import ar.edu.utn.frba.dds.dtos.PaginacionRequest;
import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoDTO;
import ar.edu.utn.frba.dds.dtos.response.HechosPageResponse;
import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Mappers.ColeccionMapper;
import ar.edu.utn.frba.dds.models.entity.Mappers.HechoOutputMapper;
import ar.edu.utn.frba.dds.dtos.request.ColeccionForm;
import ar.edu.utn.frba.dds.dtos.request.CriterioSeleccionado;
import ar.edu.utn.frba.dds.models.entity.consenso.IConsenso;
import ar.edu.utn.frba.dds.models.entity.consenso.impl.AlgoritmosFactory;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.models.entity.consenso.AlgoConsenso;
import ar.edu.utn.frba.dds.dtos.request.FiltroHechosDTO;
import ar.edu.utn.frba.dds.dtos.response.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.dtos.response.HechoOutputDTO;
import ar.edu.utn.frba.dds.services.IHechosService;
import ar.edu.utn.frba.dds.models.entity.ModoNavegacion;
import ar.edu.utn.frba.dds.models.entity.Coleccion;

import ar.edu.utn.frba.dds.models.entity.Hecho;

import ar.edu.utn.frba.dds.models.entity.criterios.ColeccionCriterio;
import ar.edu.utn.frba.dds.models.entity.criterios.CriteriosApplier;
import ar.edu.utn.frba.dds.models.repositories.IColeccionesRepository;
import ar.edu.utn.frba.dds.models.repositories.IHechosRepository;
import ar.edu.utn.frba.dds.services.IColeccionesService;

import java.util.*;

import ar.edu.utn.frba.dds.models.entity.criterios.CriteriosFactory;
import ar.edu.utn.frba.dds.utils.JwtUtil;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;


import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.lang.Math.min;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ColeccionesService implements IColeccionesService {

    private final IHechosRepository hechosRepository;
    private final IColeccionesRepository coleccionRepository;
    private final IFuenteRepository fuenteRepository;
    private JwtUtil jwtUtil;
    @Autowired
    private AlgoritmosFactory algoritmosFactory;

    private final ColeccionMapper coleccionMapper;
    private final CriteriosApplier criteriosApplier;
    private final CriteriosFactory criteriosFactory;
    private final HechoOutputMapper hechoMapper;

    @Transactional
    @Override
    public ColeccionOutputDTO crearColeccion(ColeccionForm dto) {
        System.out.println(dto);
        Coleccion coleccion = new Coleccion();

        // 1. Seteos Básicos
        coleccion.setHandle(String.valueOf(UUID.randomUUID()));
        coleccion.setTitulo(dto.getTitulo());
        coleccion.setDescripcion(dto.getDescripcion());
        // Parseo seguro del Enum
        if (dto.getAlgoritmoConsenso() != null) {
            coleccion.setAlgoritmoConsenso(AlgoConsenso.fromString(dto.getAlgoritmoConsenso()));
        }

        // 2. SETEAR FUENTES (Optimizado)
        // En lugar de un for con findById uno por uno, traemos todas juntas
        List<Fuente> fuentesSeleccionadas = new ArrayList<>();
        if (dto.getFuentes() != null && !dto.getFuentes().isEmpty()) {
            fuentesSeleccionadas = fuenteRepository.findAllById(dto.getFuentes());
            coleccion.setFuentes(fuentesSeleccionadas);
        }

        // 3. SETEAR CRITERIOS
        List<CriterioSeleccionado> criteriosForm = dto.getCriteriosSeleccionados();
        if (criteriosForm != null) {
            for (CriterioSeleccionado criterioDto : criteriosForm) {
                ColeccionCriterio criterioEntity = criteriosFactory.crearCriterio(criterioDto);
                criterioEntity.setColeccion(coleccion);
                coleccion.addCriterio(criterioEntity);
            }
        }

        // ---------------------------------------------------------------
        // 4. LA MAGIA: OBTENER HECHOS (El cambio importante)
        // ---------------------------------------------------------------

        if (!fuentesSeleccionadas.isEmpty()) {
            // ERROR ANTERIOR: fuente.getHechos() -> Esto explotaba memoria y ya no existe la lista.

            // SOLUCIÓN NUEVA: "Repositorio, dame los hechos que pertenezcan a alguna de estas fuentes"
            // Esto hace una sola consulta SQL optimizada.
            List<Hecho> hechosCandidatos = hechosRepository.findDistinctByFuentesIn(fuentesSeleccionadas);

            System.out.println("Hechos candidatos encontrados: " + hechosCandidatos.size());

            // Ahora delegamos a tu lógica de dominio que filtra por fecha, keyword, etc.
            coleccion.agregarHechosQueCumplen(hechosCandidatos);
        }

        System.out.println("Hechos finales en la coleccion: " + coleccion.getHechosColeccion().size());
        coleccionRepository.save(coleccion);

        return ColeccionMapper.toDTO(coleccion);
    }

    @Override
    public Set<ColeccionOutputDTO> obtenerTodas() {
        return coleccionRepository.findAll()
                .stream()
                .map(ColeccionMapper::toDTO)
                .collect(Collectors.toSet());
    }

    @Override
    public List<ColeccionOutputDTO> obtenerPagina(Pageable pageable){
        return coleccionRepository
                .findAll(pageable)
                .stream()
                .map(ColeccionMapper::toDTO)
                .collect(Collectors.toList());
    }
/*
    @Transactional
    @Override
    public ColeccionOutputDTO actualizarColeccion(String handle, ColeccionForm criterioSeleccionado) {
        Coleccion coleccion = coleccionRepository.findByHandle(handle);
        coleccion.setTitulo(criterioSeleccionado.getNombre());
        coleccion.setDescripcion(criterioSeleccionado.getDescripcion());
        coleccionRepository.save(coleccion);
        return ColeccionMapper.toDTO(coleccion);
    }
*/
    @Transactional
    @Override
    public void eliminarColeccion(String handle) {
      int rows = coleccionRepository.deleteByHandle(handle);
      coleccionRepository.flush();
      if (rows == 0) {
        throw new jakarta.persistence.EntityNotFoundException(
            "No existe la colección con handle: " + handle);
      }
    }

    @Transactional
    @Override
    public ColeccionForm actualizarColeccion(ColeccionForm coleccionForm){
        Coleccion coleccion = coleccionRepository.findByHandle(coleccionForm.getHandle());
        coleccion.setTitulo(coleccionForm.getTitulo());
        coleccion.setDescripcion(coleccionForm.getDescripcion());
        coleccion.setAlgoritmoConsenso(AlgoConsenso.fromString(coleccionForm.getAlgoritmoConsenso()));

        for (Long idFuente : coleccionForm.getFuentes()){
            Fuente fuente = fuenteRepository.findById(idFuente).orElse(null);
            if (fuente != null && !coleccion.getFuentes().contains(fuente)) {
                coleccion.addFuente(fuente);
            }
        }
        if(coleccionForm.getCriteriosSeleccionados() != null && !coleccionForm.getCriteriosSeleccionados().isEmpty()){
            coleccion.getCriterios().clear();
            for(CriterioSeleccionado  criterioSeleccionado : coleccionForm.getCriteriosSeleccionados()){
                ColeccionCriterio criterioSeleccionado1 = criteriosFactory.crearCriterio(criterioSeleccionado);
                coleccion.addCriterio(criterioSeleccionado1);
            }
        }
        coleccionRepository.save(coleccion);
        return coleccionForm;
    }

    public HechosPageResponse obtenerHechos(PaginacionRequest r) {

        // 1. OBTENER LA CONFIGURACIÓN REAL DE LA COLECCIÓN
        // Buscamos la entidad que representa al dueño del 'handle' para saber qué algoritmo eligió
        Coleccion coleccion = coleccionRepository.findByHandle(r.getHandle());

        // 2. DETERMINAR EL ALGORITMO A USAR
        AlgoConsenso tipoAlgoritmo;

        if ("curado".equalsIgnoreCase(r.getModoNavegacion())) {
            // CLAVE: Usamos el algoritmo que el usuario configuró para esta colección
            // Asumo que tu entidad Coleccion tiene un getter getAlgoritmo() que devuelve el Enum AlgoConsenso
            tipoAlgoritmo = coleccion.getAlgoritmoConsenso();
        } else {
            // Si es irrestricto, forzamos a que no use ninguno (pasan todos)
            tipoAlgoritmo = AlgoConsenso.NINGUNO;
        }

        // 3. OBTENER LA ESTRATEGIA DESDE LA FACTORY
        IConsenso estrategia = algoritmosFactory.crear(tipoAlgoritmo);

        // 4. TRAER TODOS LOS CANDIDATOS DE BASE DE DATOS
        // Usamos un tamaño de página muy grande para simular "traer todo" y filtrar en memoria.
        // Pasamos 'false' en el parámetro 'curado' de la query SQL para que NO filtre nada por SQL
        // y deje que la estrategia de Java decida.
        Pageable traerTodo = PageRequest.of(0, 10000, Sort.by(Sort.Direction.DESC, "fechaCreacion", "id"));

        Page<Hecho> pageBD = hechosRepository.buscarFiltrado(
                r.getHandle(),
                false,
                r.getDesde(), r.getHasta(),
                r.getCatId(), r.getCatNombre(),
                r.getFuenteId(), r.getFuenteNombre(),
                r.getUbicTxt(),
                r.getLat(), r.getLon(), r.getRadioKm(),
                traerTodo
        );

        List<Hecho> hechosCandidatos = pageBD.getContent();

        // 5. APLICAR ESTRATEGIA EN MEMORIA
        // Aquí es donde 'estrategia' puede ser MayoriaAbsoluta, Simple, Multiples, etc.
        // dependiendo de lo que recuperamos en el paso 1.
        List<Hecho> hechosFiltrados = estrategia.aplicar(hechosCandidatos);

        // 6. PAGINACIÓN MANUAL EN MEMORIA
        // Como filtramos la lista original, el tamaño cambió, así que calculamos la "sublista"
        // que corresponde a la página solicitada por el frontend.
        int totalElements = hechosFiltrados.size();
        int pageSize = r.getPageSize();
        int pageNumber = r.getPage();

        int start = pageNumber * pageSize;
        int end = Math.min(start + pageSize, totalElements);

        List<Hecho> listaPaginada;

        if (start >= totalElements) {
            listaPaginada = new ArrayList<>();
        } else {
            listaPaginada = hechosFiltrados.subList(start, end);
        }

        // 7. MAPEO Y RETORNO
        List<HechoOutputDTO> content = listaPaginada.stream()
                .map(hechoMapper::toDto)
                .collect(Collectors.toList());

        return new HechosPageResponse(content, totalElements);
    }


    public List<HechoDTO> obtenerHechosRandom(int cantidad) {
        // 1. La DB nos da exactamente 'cantidad' hechos aleatorios de CUALQUIER fuente
        List<Hecho> hechosSeleccionados = hechosRepository.findRandomHechos(cantidad);

        // 2. Usamos el Mapper para convertir a DTO (Reutiliza código)
        // Suponiendo que tienes inyectado HechoMapper hechosMapper;
        List<HechoDTO> respuesta = new ArrayList<>();

        for (Hecho h : hechosSeleccionados) {
            HechoDTO dto = new HechoDTO();
            dto.setTitulo(h.getTitulo());
            dto.setDescripcion(h.getDescripcion());
            if(h.getCategoria() != null) dto.setCategoria(h.getCategoria().getNombre());
            if(h.getCoordenada() != null) {
                dto.setLatitud(h.getCoordenada().getLatitud());
                dto.setLongitud(h.getCoordenada().getLongitud());
            }
            respuesta.add(dto);

        }

        return respuesta;
    }



    /*@Override
    public Set<HechoOutputDTO> obtenerHechos(String handle) {
        return obtenerHechos(handle, ModoNavegacion.IRRESTRICTA);
    }

    @Override
    public Set<HechoOutputDTO> obtenerHechos(String handle, ModoNavegacion modo) {
        Coleccion col = requireColeccion(handle);
        Set<Fuente> fuentes = col.getFuentes();
        if (fuentes == null || fuentes.isEmpty()) return Collections.emptySet();

        List<ColeccionCriterio> criterios = col.getCriterios().stream()
                .sorted(Comparator.comparing(ColeccionCriterio::getId))
                .toList();

        List<Hecho> candidatos = hechosRepository.findAllByFuenteIn(
                fuentes,
                Sort.by(Sort.Direction.DESC, "fechaDelHecho")
        );

        Stream<Hecho> stream = candidatos.stream()
                .filter(h -> criteriosApplier.cumple(criterios, h));


        if (modo == ModoNavegacion.CURADA) {
            // asumimos que el batch de consenso ya marcó h.setCurado(true)
            stream = stream.filter(Hecho::isCurado);
        }


        Set<HechoOutputDTO> collect = stream
                .map(hechoMapper::toDto)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return collect;
    }*/


    @Transactional
    @Override
    public ColeccionOutputDTO cambiarAlgoritmo(String handle, String algoritmo) {
        Coleccion coleccion = requireColeccion(handle);
        coleccion.setAlgoritmoConsenso(AlgoConsenso.fromString(algoritmo));
        coleccionRepository.save(coleccion);
        return ColeccionMapper.toDTO(coleccion);
    }
    @Transactional
    @Override
    public void agregarFuente(String handle, Fuente fuente) {
        Coleccion coleccion = requireColeccion(handle);
        coleccion.getFuentes().add(fuente);
        coleccionRepository.save(coleccion);
    }
    @Transactional
    @Override
    public void quitarFuente(String handle, Long fuenteId) {
        Coleccion coleccion = requireColeccion(handle);
        if (coleccion.getFuentes() != null) {
            coleccion.getFuentes().removeIf(f -> Objects.equals(f.getId(), fuenteId));
            coleccionRepository.save(coleccion);
        }
    }

    public void recalcularColeccion(List<Hecho> hechos, Fuente fuente){
        List<Coleccion> colecciones = coleccionRepository.findByFuentes(fuente);
        for (Coleccion coleccion: colecciones) {
            coleccion.agregarHechosQueCumplen(hechos);
        }
    }
    /*
    @Override
    public Set<HechoOutputDTO> obtenerHechosFiltrados(String handle, ModoNavegacion modo, Set<FiltroHechosDTO> filtros) {
        Coleccion col = requireColeccion(handle);

        Set<Fuente> fuentes = col.getFuentes();
        if (fuentes == null || fuentes.isEmpty()) return Collections.emptySet();

        List<Hecho> candidatos = hechosRepository.findAllByFuenteIn(
                fuentes, Sort.by(Sort.Direction.DESC, "fechaDelHecho")
        ).stream().filter(Hecho::estaActivo).toList();

        List<ColeccionCriterio> criteriosColeccion = col.getCriterios().stream()
                .sorted(Comparator.comparing(ColeccionCriterio::getId))
                .toList();

        List<ColeccionCriterio> criteriosRequest = Optional.ofNullable(filtros)
                .orElseGet(Set::of)
                .stream()
                .map(criteriosFactory::fromFiltro)
                .toList();

        Stream<Hecho> stream = candidatos.stream()
                .filter(h -> criteriosApplier.cumple(criteriosColeccion, h))
                .filter(h -> criteriosApplier.cumple(criteriosRequest, h));

        if (modo == ModoNavegacion.CURADA) {
            stream = stream.filter(Hecho::isCurado);
        }

        return stream
                .map(hechoMapper::toDto)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }



    */

    public List<ColeccionOutputDTO> obtenerColeccionRandom(int cantidad){
        List<Coleccion> todasLasColecciones = coleccionRepository.findAll();

        if (todasLasColecciones.isEmpty()){
            return Collections.emptyList();
        }
        List<Coleccion> colecciones = todasLasColecciones.stream()
            .limit(cantidad)
            .toList();

        List<ColeccionOutputDTO> respuesta = new ArrayList<>();

        for (Coleccion coleccion : colecciones) {
            ColeccionOutputDTO dto = new ColeccionOutputDTO();
            dto.setTitulo(coleccion.getTitulo());
            dto.setDescripcion(coleccion.getDescripcion());
            dto.setHandle(coleccion.getHandle());
            if(coleccion.getAlgoritmoConsenso()!=null){
                dto.setAlgoritmoConsenso(coleccion.getAlgoritmoConsenso().name());
            }
            respuesta.add(dto);
        }
        return respuesta;
    }

    @Override
    public Long obtenerCantColecciones(){
        return coleccionRepository.count();
    }

    private Coleccion requireColeccion(String handle) {
        Coleccion c = coleccionRepository.findByHandle(handle);
        if (c == null) throw new RuntimeException("Colección no encontrada: " + handle);
        return c;
    }
/*
    private List<Fuente> traerFuentesPorTipos(Set<TipoFuente> tipos) {
        if (tipos == null || tipos.isEmpty()) return List.of();

        List<Fuente> todas = fuenteRepository.findAll();
        return todas.stream()
                .filter(f -> tipos.stream().anyMatch(t -> coincide(f, t)))
                .toList();
    }

    private boolean coincide(Fuente f, TipoFuente t) {
        switch (t) {
            case DINAMICA: return f instanceof FuenteDinamica;
            case ESTATICA: return f instanceof FuenteEstatica;
            case PROXY:    return f instanceof FuenteProxy;
            case METAMAPA: return f instanceof FuenteMetamapa;
            default:       return false;
        }
    }

*/

}
