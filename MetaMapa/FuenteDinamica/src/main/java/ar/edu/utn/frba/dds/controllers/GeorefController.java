package ar.edu.utn.frba.dds.controllers;
import ar.edu.utn.frba.dds.Services.impl.GeorefService;
import ar.edu.utn.frba.dds.dtos.GeorefDireccionDTO;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/georef")
public class GeorefController {

    private final GeorefService georefService;

    public GeorefController(GeorefService georefService) {
        this.georefService = georefService;
    }

    @GetMapping("/autocomplete")
    public List<GeorefDireccionDTO> autocomplete(
            @RequestParam String texto,
            @RequestParam(defaultValue = "8") int max) {

        return georefService.buscarDirecciones(texto, max);
    }
}

