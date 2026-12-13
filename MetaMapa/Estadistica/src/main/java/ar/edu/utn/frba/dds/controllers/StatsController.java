package ar.edu.utn.frba.dds.controllers;

import lombok.extern.slf4j.Slf4j;


import ar.edu.utn.frba.dds.dtos.inputs.StatsFilterDTO;
import ar.edu.utn.frba.dds.dtos.inputs.StatsInputDTO;
import ar.edu.utn.frba.dds.dtos.outputs.StatsOutputDTO;
import ar.edu.utn.frba.dds.models.entities.coleccionesYHechos.Coleccion;
import ar.edu.utn.frba.dds.models.entities.coleccionesYHechos.Hecho;
import ar.edu.utn.frba.dds.models.entities.stats.FilterStorage;
import ar.edu.utn.frba.dds.services.impl.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping()
public class StatsController {
    @Autowired
    private FilterStorage filterStorage;

    @Autowired
    StatsService statsService;

    @GetMapping("/stats")
    public ResponseEntity<Set<StatsOutputDTO>> getStats() {
        return ResponseEntity.status(HttpStatus.OK).body(statsService.getStats());
    }

    @GetMapping(value = "/report", produces = "text/csv")
    public ResponseEntity<Resource> getReport() throws IOException {
        String fileName = "estadisticas.csv";
        byte[] data = statsService.generateUnifiedReport();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(new ByteArrayResource(data));
    }


    @PostMapping("/setFilter")
    public void setFilter(@RequestBody StatsFilterDTO filtro) {
        filterStorage.setFilter(filtro);
    }

    // PRUEBA
    @PostMapping("/enviarColecciones")
    public ResponseEntity<String> enviarColecciones(@RequestBody StatsInputDTO statsInputDTO) {
        if (statsInputDTO == null || statsInputDTO.getColecciones() == null || statsInputDTO.getColecciones().isEmpty()) {
            return ResponseEntity.badRequest().body("No se enviaron colecciones");
        }

        log.debug("Colecciones recibidas:");
        Set<Coleccion> colecciones = statsInputDTO.getColecciones();
        statsService.pruebaStats(statsInputDTO);

        return ResponseEntity.ok("Colecciones recibidas correctamente");
    }
}
