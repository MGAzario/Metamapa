package ar.edu.utn.frba.dds.services.impl;

import ar.edu.utn.frba.dds.dtos.PaginacionRequest;
import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoDTO;
import ar.edu.utn.frba.dds.dtos.response.HechosPageResponse;
import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Mappers.ColeccionMapper;
import ar.edu.utn.frba.dds.models.entity.Mappers.HechoOutputMapper;
import ar.edu.utn.frba.dds.dtos.request.ColeccionForm;
import ar.edu.utn.frba.dds.dtos.request.CriterioSeleccionado;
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

    private final ColeccionMapper coleccionMapper;
    private final CriteriosApplier criteriosApplier;
    private final CriteriosFactory criteriosFactory;
    private final HechoOutputMapper hechoMapper;

    @Transactional
    @Override
    public ColeccionOutputDTO crearColeccion(ColeccionForm dto) {
        System.out.println(dto);
        Coleccion coleccion = new Coleccion();

        coleccion.setHandle(String.valueOf(UUID.randomUUID()));
        coleccion.setTitulo(dto.getTitulo());
        coleccion.setDescripcion(dto.getDescripcion());
        coleccion.setAlgoConsenso(AlgoConsenso.fromString(dto.getAlgoritmoConsenso()));
        //coleccion.setCreadoPor(dto.get());
        // TODO usar logica de get username de la auth
        // SETEAR FUENTES
        List<Long> idFuentes = dto.getFuentes();
        if (idFuentes != null && !idFuentes.isEmpty()) {
            for (Long idFuente : idFuentes) {
                Fuente fuente = fuenteRepository.findById(idFuente).orElse(null);
                if (fuente != null) {
                    coleccion.addFuente(fuente);
                }
            }
        }

        //coleccion.setAlgoConsenso(null);

        //SETEAR CRITERIOS
        List<CriterioSeleccionado> criterios = dto.getCriteriosSeleccionados();
        for (CriterioSeleccionado criterio : criterios) {
            ColeccionCriterio coleccionCriterio = criteriosFactory.crearCriterio(criterio);
            coleccionCriterio.setColeccion(coleccion);
            coleccion.addCriterio(coleccionCriterio);
        }
        List<Fuente> fuentes = coleccion.getFuentes();
        System.out.println(fuentes);
        for (Fuente fuente : fuentes) {
            List<Hecho> hechos = fuente.getHechos();
            System.out.println("Hechos " + hechos.size());
            coleccion.agregarHechosQueCumplen(hechos);
        }
        System.out.println("Hechos en la coleccion: " + coleccion.getHechosColeccion());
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
        coleccion.setAlgoConsenso(AlgoConsenso.fromString(coleccionForm.getAlgoritmoConsenso()));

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
        boolean curado = "curado".equalsIgnoreCase(r.getModoNavegacion());
        Pageable p = PageRequest.of(r.getPage(), r.getPageSize(),
                Sort.by(Sort.Direction.DESC, "fechaDelHecho","id"));

        Page<Hecho> page = hechosRepository.buscarFiltrado(
                r.getHandle(), curado,
                r.getDesde(), r.getHasta(),
                r.getCatId(), r.getCatNombre(),
                r.getFuenteId(), r.getFuenteNombre(),
                r.getUbicTxt(),
                r.getLat(), r.getLon(), r.getRadioKm(),
                p
        );

        List<HechoOutputDTO> content = page.getContent().stream()
                .map(hechoMapper::toDto).toList();

        return new HechosPageResponse(content, (int) page.getTotalElements());
    }


    public List<HechoDTO> obtenerHechosRandom(int cantidad) {
        // Obtener todos los hechos de todas las colecciones
        List<Hecho> todosLosHechos = new ArrayList<>();

        // Suponiendo que tenés acceso a todas las colecciones
        Optional<Fuente> estatica = fuenteRepository.findByNombre("estatica");
        if (estatica.isPresent()) {
            todosLosHechos =  estatica.get().getHechos();
        }

        if (todosLosHechos.isEmpty()) {
            return Collections.emptyList();
        }

        // Mezclar los hechos para randomizar
        Collections.shuffle(todosLosHechos);

        // Limitar la cantidad a devolver
        List<Hecho> hechosSeleccionados = todosLosHechos.stream()
            .limit(cantidad)
            .toList();

        List<HechoDTO> respuesta = new ArrayList<>();

        for (Hecho hecho : hechosSeleccionados) {
            HechoDTO dto = new HechoDTO();
            dto.setTitulo(hecho.getTitulo());
            dto.setDescripcion(hecho.getDescripcion());
            dto.setCategoria(hecho.getCategoria().getNombre());
            dto.setLatitud(hecho.getCoordenada().getLatitud());
            dto.setLongitud(hecho.getCoordenada().getLongitud());
            respuesta.add(dto);
        }

        // Mapear a DTO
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
        //coleccion.setAlgoConsenso(AlgoConsenso.fromString(algoritmo));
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
            if(coleccion.getAlgoConsenso()!=null){
                dto.setAlgoritmo(coleccion.getAlgoConsenso().name());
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
