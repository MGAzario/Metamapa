package ar.edu.utn.frba.dds.services.impl;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.config.FuenteInfo;
import ar.edu.utn.frba.dds.config.FuentesConfig;
import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoDinamicaDTO;
import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoEstaticaDTO;
import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoUniversalDTO;
import ar.edu.utn.frba.dds.dtos.response.HechoOutputDTO;
import ar.edu.utn.frba.dds.models.entity.Coordenada;
import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.entity.Mappers.HechoOutputMapper;
import ar.edu.utn.frba.dds.models.entity.Mappers.hechosMappers.HechoAdapter;
import ar.edu.utn.frba.dds.models.entity.integracion.IFuenteDatos;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.models.repositories.IHechosRepository;
import ar.edu.utn.frba.dds.services.IColeccionesService;
import ar.edu.utn.frba.dds.services.IHechosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Sort;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@Slf4j
@Service
public class HechosService implements IHechosService {

    private final FuentesConfig fuentesConfig;
    private final Map<String, HechoAdapter> adapters;
    private final IHechosRepository hechoRepository;
    private final IFuenteRepository fuenteRepository;
    private final WebClient webClient;
    private final IColeccionesService coleccionesService;
    private final HechoOutputMapper hechoOutputMapper;
    private final RestTemplate restTemplate;

  // Constructor con inyección de dependencias
    public HechosService(List<HechoAdapter> adaptersList,
                         FuentesConfig fuentesConfig,
                         IHechosRepository hechoRepository,
                         IFuenteRepository fuenteRepository,
                         IColeccionesService coleccionesService,
                         HechoOutputMapper hechoOutputMapper,
                         RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.adapters = adaptersList.stream()
                .collect(Collectors.toMap(
                        a -> a.getClass().getAnnotation(Component.class).value(), // el nombre del bean
                        Function.identity()
                ));
        this.fuentesConfig = fuentesConfig;
        this.hechoRepository = hechoRepository;
        this.fuenteRepository = fuenteRepository;
        this.coleccionesService = coleccionesService;
        this.webClient = WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(
                        HttpClient.create().responseTimeout(Duration.ofSeconds(5))
                ))
                .exchangeStrategies(ExchangeStrategies.builder()
                        .codecs(configurer -> configurer
                                .defaultCodecs()
                                .maxInMemorySize(16 * 1024 * 1024)) // 16 MB
                        .build())
                .build();
      this.hechoOutputMapper = hechoOutputMapper;
    }
    @Override
    public void actualizarFuentes(){

    }
    /*
    public void actualizarFuentes() {
        log.debug(String.format("Actualizando..."));

        List<Map.Entry<String, FuenteInfo>> fuentesAProcesar = new ArrayList<>();

        // Agregar fuentes NO-PROXY
        fuentesAProcesar.add(Map.entry("estatica", fuentesConfig.getEstatica()));

        for (Map.Entry<String, FuenteInfo> entry : fuentesAProcesar) {
            String nombre = entry.getKey();
            FuenteInfo info = entry.getValue();

            // Saltar MetaMapa (tipo PROXY)
            if ("PROXY".equalsIgnoreCase(info.getTipo())) {
                log.debug("⏩ Saltando fuente MetaMapa: " + nombre);
                continue;
            }
            log.debug("{}", nombre);
            try {
                // Obtener la fuente de BD o crearla si no existe
                Fuente fuenteDB = fuenteRepository.findByNombre(nombre)
                        .orElseGet(() -> {
                            log.debug("✨ Creando nueva entidad Fuente: " + nombre);
                            Fuente nuevaFuente = new Fuente();
                            nuevaFuente.setNombre(nombre);
                            return fuenteRepository.save(nuevaFuente);
                        });
                log.debug("{}", nombre + " - " + fuenteDB.getNombre());

                // Llamada al servicio externo

                HechoAdapter adapter = adapters.get(info.getTipo().toUpperCase());
                if (adapter == null) {
                    throw new IllegalStateException("No se encontró adapter para tipo: " + info.getTipo());
                }

                List<Hecho> nuevos = new ArrayList<>();
                List<Hecho> existentes = new ArrayList<>();

                webClient.get()
                        .uri(info.getUrl() + "/hechos")
                        .retrieve()
                        .bodyToFlux(getDtoClassForTipo(info.getTipo()))
                        .flatMap(dto -> Flux.fromIterable(adapter.mapToHechos(dto, fuenteDB)))
                        .collectList() // Esperamos a que lleguen todos los hechos
                        .doOnNext(hechosProcesados -> {
                            for (Hecho hecho : hechosProcesados) {
                                Optional<Hecho> existenteOpt = hechoRepository.findByTitulo(hecho.getTitulo());
                                if (existenteOpt.isPresent()) {
                                    Hecho existente = existenteOpt.get();
                                    existente.setDescripcion(hecho.getDescripcion());
                                    existente.setCategoria(hecho.getCategoria());
                                    existente.setCoordenada(hecho.getCoordenada());
                                    existente.setFechaDelHecho(hecho.getFechaDelHecho());
                                    existentes.add(existente);
                                } else {
                                    nuevos.add(hecho);
                                }
                            }
                            hechoRepository.saveAll(existentes);
                            hechoRepository.saveAll(nuevos);
                        })
                        .doOnError(err -> log.error("❌ Error en stream de hechos: " + err.getMessage()))
                        .block(); // Esperamos a que termine todo
                fuenteRepository.save(fuenteDB);
                coleccionesService.recalcularColeccion(nuevos, fuenteDB);
            } catch (Exception e) {
                log.error("❌ Error procesando la fuente " + info.getUrl() + ": " + e.getMessage());
            }

        }
    }
*/
  public List<HechoOutputDTO> obtenerHechosDeUsuario(Long usuario) {
      List<Hecho> hechos = hechoRepository.findHechosByUsuarioId(usuario, Sort.by("usuarioId"));
      List<HechoOutputDTO> hechoOutputDTOs = new ArrayList<>();
      for(Hecho h:hechos) {
        hechoOutputDTOs.add(hechoOutputMapper.toDto(h));
      }
      return hechoOutputDTOs;
  };

  private Class<?> getDtoClassForTipo(String tipo) {
        return switch (tipo.toUpperCase()) {
            case "DINAMICA" -> HechoDinamicaDTO[].class;
            case "ESTATICA" -> HechoEstaticaDTO[].class;
            default -> Object[].class;
        };
    }
    @Override
    public Long obtenerCantHechos(){
       return hechoRepository.count();
    }
}




