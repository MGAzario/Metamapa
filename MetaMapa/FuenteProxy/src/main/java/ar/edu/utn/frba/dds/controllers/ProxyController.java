package ar.edu.utn.frba.dds.controllers;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.models.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.services.ProxyService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/proxy")
public class ProxyController {

    ProxyService proxyService;
    public ProxyController(ProxyService proxyService) {
        this.proxyService = proxyService;
    }

    @GetMapping("/hechos")
    public List<HechoOutputDto> obtenerHechos() {
        log.debug("Iniciando obtenerHecho");
        return proxyService.obtenerHechos();
    }

    @GetMapping("/fuentes")
    public List<String> obtenerFuentes() {
        return proxyService.obtenerFuentes();
    }
}
