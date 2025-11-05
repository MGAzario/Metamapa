package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.models.impl.Hecho;
import ar.edu.utn.frba.dds.services.iFuenteCatedraService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;


@RestController
@RequestMapping("/api")

public class FuenteCatedraController {
    private final iFuenteCatedraService hechoService;

    public FuenteCatedraController(iFuenteCatedraService hechoService) {
        this.hechoService = hechoService;
    }

    @GetMapping("/hechos")
    public Mono<List<Hecho>>obtenerHechos(){
        return hechoService.obtenerHechos();
    }

    @GetMapping("/hechos/{id}")
    public Mono<List<Hecho>> obtenerHechos(Long id){
        return hechoService.obtenerHechos(id);
    }
}