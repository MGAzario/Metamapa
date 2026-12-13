package ar.edu.utn.frba.dds.services.impl;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoUniversalDTO;
import ar.edu.utn.frba.dds.dtos.response.HechoOutputDTO;
import ar.edu.utn.frba.dds.models.entity.Categoria;
import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.entity.integracion.HechosMapper;
import ar.edu.utn.frba.dds.models.entity.integracion.IFuenteDatos;
import ar.edu.utn.frba.dds.models.repositories.ICategoriaRepository;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.models.repositories.IHechosRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AgregadorService {

    private final List<IFuenteDatos> adaptadores;
    private HechosMapper hechosMapper;
    private IHechosRepository hechosRepository;
    private IFuenteRepository fuenteRepository;
    private ICategoriaRepository categoriaRepository;

    public AgregadorService(List<IFuenteDatos> adaptadores,
                            HechosMapper hechosMapper,
                            IHechosRepository hechosRepository,
                            IFuenteRepository fuenteRepository,
                            ICategoriaRepository categoriaRepository) {
        this.adaptadores = adaptadores;
        this.hechosMapper = hechosMapper;
        this.hechosRepository = hechosRepository;
        this.fuenteRepository = fuenteRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public void obtenerTodosLosHechos() {

        for (IFuenteDatos adapter : adaptadores) {

            long start = System.currentTimeMillis();
            List<HechoUniversalDTO> dtos = adapter.obtenerDatos();
            if (dtos.isEmpty()) continue;

            List<String> nombresFuentesAdapter = adapter.getFuentesDisponibles();
            List<Fuente> fuentesEntities = fuenteRepository.findByNombreIn(nombresFuentesAdapter);
            Map<String, Fuente> mapaFuentes = fuentesEntities.stream()
                    .collect(Collectors.toMap(Fuente::getNombre, f -> f));

            List<Categoria> categoriasExistentes = categoriaRepository.findAll();
            Map<String, Categoria> mapaCategorias = new HashMap<>();
            categoriasExistentes.forEach(c -> mapaCategorias.put(c.getNombre(), c));

            Set<String> titulosABuscar = dtos.stream()
                    .map(HechoUniversalDTO::getTitulo)
                    .collect(Collectors.toSet());

            List<Hecho> hechosExistentesList = hechosRepository.findByTituloInWithFuentes(titulosABuscar);

            // 1. TU FIX: Merge function para evitar crash si ya hay duplicados en BD
            Map<String, Hecho> mapaHechosExistentes = hechosExistentesList.stream()
                    .collect(Collectors.toMap(
                            Hecho::getTitulo,
                            h -> h,
                            (existente, reemplazo) -> existente
                    ));

            List<Hecho> listaParaGuardar = new ArrayList<>();

            for (HechoUniversalDTO dto : dtos) {
                Hecho hechoEntidad;

                // --- Lógica de Categorías ---
                Categoria categoria = null;
                if (dto.getCategoria() != null) {
                    if (mapaCategorias.containsKey(dto.getCategoria())) {
                        categoria = mapaCategorias.get(dto.getCategoria());
                    } else {
                        categoria = new Categoria();
                        categoria.setNombre(dto.getCategoria());
                        categoria = categoriaRepository.save(categoria);
                        mapaCategorias.put(categoria.getNombre(), categoria);
                    }
                }

                // --- Lógica de Hechos (CON CORRECCIÓN DE BUCLE) ---
                if (mapaHechosExistentes.containsKey(dto.getTitulo())) {
                    // Si existe (en BD o creado hace milisegundos en este loop)
                    hechoEntidad = mapaHechosExistentes.get(dto.getTitulo());
                    hechosMapper.updateEntity(hechoEntidad, dto, categoria);
                } else {
                    // Si es nuevo
                    hechoEntidad = hechosMapper.toEntity(dto, categoria);

                    // 2. NUEVO FIX: Lo metemos al mapa AHORA MISMO.
                    // Si el siguiente DTO tiene el mismo título, entrará al 'if' de arriba
                    // en vez de crear otro nuevo.
                    mapaHechosExistentes.put(dto.getTitulo(), hechoEntidad);
                }

                // --- Lógica de Fuentes ---
                String nombreFuenteOrigen = dto.getTipoFuente();
                Fuente fuenteCorrespondiente = mapaFuentes.get(nombreFuenteOrigen);

                if (fuenteCorrespondiente != null) {
                    if (!hechoEntidad.getFuentes().contains(fuenteCorrespondiente)) {
                        hechoEntidad.agregarFuente(fuenteCorrespondiente);
                    }
                }

                // Evitamos agregar el mismo objeto Java dos veces a la lista de save
                if (!listaParaGuardar.contains(hechoEntidad)) {
                    listaParaGuardar.add(hechoEntidad);
                }
            }

            hechosRepository.saveAll(listaParaGuardar);
            hechosRepository.flush();

            log.debug("Procesados " + dtos.size() + " hechos en " + (System.currentTimeMillis() - start) + "ms");
        }
    }

    @Transactional
    public void sincronizarCatalogoDeFuentes() {
        Set<String> nombresExistentes = new HashSet<>(fuenteRepository.findAllNombres());

        List<Fuente> nuevasFuentesParaGuardar = new ArrayList<>();

        for (IFuenteDatos adapter : adaptadores) {
            List<String> fuentesDelAdapter = adapter.getFuentesDisponibles();

            for (String nombreFuente : fuentesDelAdapter) {
                if (!nombresExistentes.contains(nombreFuente)) {
                    Fuente nueva = new Fuente();
                    nueva.setNombre(nombreFuente);
                    nuevasFuentesParaGuardar.add(nueva);
                    nombresExistentes.add(nombreFuente);
                }
            }
        }

        if (!nuevasFuentesParaGuardar.isEmpty()) {
            fuenteRepository.saveAll(nuevasFuentesParaGuardar);
            log.debug("Se detectaron y guardaron " + nuevasFuentesParaGuardar.size() + " nuevas fuentes.");
        }
    }

}
