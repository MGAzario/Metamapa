package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.services.IHechosService;
import ar.edu.utn.frba.dds.services.impl.AgregadorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/fuentes")
public class FuentesController {
    AgregadorService agregadorService;

    public FuentesController(AgregadorService agregadorService) {
        this.agregadorService = agregadorService;
    }

    @GetMapping("/actualizar")
    public void actualizarFuentes(@RequestHeader("Authorization") String token) {
        System.out.println("Token recibido en Agregador: " + token);
        agregadorService.sincronizarCatalogoDeFuentes();
        agregadorService.obtenerTodosLosHechos();
    }

}
