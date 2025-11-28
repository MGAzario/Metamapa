package ar.edu.utn.frba.dds.front.controllers;

import ar.edu.utn.frba.dds.front.models.dto.GeorefDireccionDTO;
import ar.edu.utn.frba.dds.front.services.ContribuyenteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/georef")
public class GeorefProxyController {

    private final ContribuyenteService contribuyenteService;

    public GeorefProxyController(ContribuyenteService contribuyenteService) {
        this.contribuyenteService = contribuyenteService;
    }

    @GetMapping("/autocomplete")
    public ResponseEntity<List<GeorefDireccionDTO>> autocomplete(
            @RequestParam("texto") String texto,
            @RequestParam(value = "max", defaultValue = "8") int max) {

        List<GeorefDireccionDTO> res = contribuyenteService.buscarDireccionesGeoref(texto, max);
        return ResponseEntity.ok(res);
    }
}
