package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.models.impl.Hecho;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;

public interface iFuenteCatedraService {
    List<Hecho> convertirHechoDesde(String json);
    Mono<List<Hecho>> obtenerHechos();
    Mono<List<Hecho>> obtenerHechos(Long id);
}