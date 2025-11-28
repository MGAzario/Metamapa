package ar.edu.utn.frba.dds.services.impl;

import ar.edu.utn.frba.dds.config.Config;
import ar.edu.utn.frba.dds.models.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.models.iAdapterHechoOutput;
import ar.edu.utn.frba.dds.models.impl.Fuente;
import ar.edu.utn.frba.dds.models.impl.Hecho;
import ar.edu.utn.frba.dds.services.iFuenteCatedraService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Setter
@Getter
public class FuenteCatedraService implements iFuenteCatedraService {
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private String token;
    private iAdapterHechoOutput hechoOutputAdapter;
    private final Fuente fuente = new Fuente();
    @Autowired
    private TokenProvider tokenProvider;

    @Autowired
    public FuenteCatedraService(WebClient.Builder builder, ObjectMapper objectMapper, Config config) {
        this.webClient = builder.baseUrl(config.getCatedraUrl()).build();
        this.objectMapper = objectMapper;
        this.fuente.setNombre("Catedra");
    }

    @Override
    public List<Hecho> convertirHechoDesde(String json) {
        try {
            HechoOutputDto[] dtoArray = objectMapper.readValue(json, HechoOutputDto[].class);
            return Arrays.stream(dtoArray).map(hechoOutputAdapter::adapter).collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public Mono<List<Hecho>> obtenerHechos() {
        return webClient.get()
                .uri("/desastres")
                .headers(headers -> headers.setBearerAuth(tokenProvider.getToken()))
                .retrieve()
                .bodyToMono(String.class).
                map(this::convertirHechoDesde)
                .doOnNext(hechos -> { fuente.getHechos().addAll(hechos);});
    }

    @Override
    public Mono<List<Hecho>> obtenerHechos(Long id) {
        return webClient.get()
                .uri("/desastres/{id}", id)
                .headers(headers -> headers.setBearerAuth(tokenProvider.getToken()))
                .retrieve()
                .bodyToMono(String.class)
                .map(this::convertirHechoDesde)
                .doOnNext(hechos -> { fuente.getHechos().addAll(hechos);});
    }
}