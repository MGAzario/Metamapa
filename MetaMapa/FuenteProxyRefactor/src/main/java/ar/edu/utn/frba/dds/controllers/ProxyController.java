package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.models.dtos.outputs.HechoOutputDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/proxy")
public class ProxyController {



    @GetMapping("/hechos")
    public List<HechoOutputDto> obtenerHechos() {

    }
}
