package ar.edu.utn.frba.dds.controllers;

import lombok.extern.slf4j.Slf4j;
import ar.edu.utn.frba.dds.dtos.outputs.HechosOutputDTO;
import ar.edu.utn.frba.dds.services.IImportadorService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@Slf4j
@RestController
@RequestMapping("/estatica")
public class HechosController {
    @Autowired
    private IImportadorService importadorService;

    @GetMapping("/hechos")
    public List<HechosOutputDTO> obtenerHechos(){
        return this.importadorService.buscarTodos();
    }

    @PostMapping("/importar")
    public ResponseEntity<?> importarHechos(@RequestParam("file") MultipartFile file) {
        log.debug("Importando archivo CSV");
        try {
            this.importadorService.importar(file);
            return ResponseEntity.ok("Archivo importado correctamente");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al importar: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }

}
