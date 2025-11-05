package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.dtos.HechoDTO;
import ar.edu.utn.frba.dds.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.models.entities.EstadoRevisionHecho;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.services.IAdministradorService;
import ar.edu.utn.frba.dds.models.entities.Sugerencia;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/administrador")
@RequiredArgsConstructor
public class CAdministradorController {
  @Autowired
  private final IAdministradorService administradorService;

  @GetMapping("/hecho/{id}")
  public ResponseEntity<HechoOutputDto> obtenerHecho(@PathVariable Long id) {
    HechoOutputDto dto = administradorService.buscarPorId(id);
    if (dto == null) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(dto);
  }

  @GetMapping
  public List<HechoOutputDto> listarHechos() {
    return administradorService.listarTodos();
  }

  @PutMapping("/revisar/{id}/{estado}")
  public ResponseEntity<String> revisarHecho(
      @PathVariable Long id,
      @PathVariable String estado,
      @RequestParam(required = false) String textoSugerencia,
      @RequestParam(required = false) Long idSugerencia
  ) {
    Hecho hecho = administradorService.buscarHechoPorId(id);
    if (hecho == null) {
      return ResponseEntity.notFound().build();
    }
    Sugerencia sugerencia = null;
    EstadoRevisionHecho estadoEnum;

    try {
      estadoEnum = EstadoRevisionHecho.valueOf(estado.toUpperCase());
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body("El estado '" + estado + "' no es válido.");
    }
    if (estadoEnum == EstadoRevisionHecho.ACEPTADO_CON_SUGERENCIA) {
      if (textoSugerencia == null || textoSugerencia.isEmpty() || idSugerencia == null) {
        return ResponseEntity.badRequest().body("Debe proporcionarse un id y un texto para la sugerencia.");
      }

      sugerencia = new Sugerencia(idSugerencia, textoSugerencia, LocalDateTime.now(), null);
    }
    administradorService.revisarHecho(hecho, estadoEnum, sugerencia);
    return ResponseEntity.ok("Revisión completada.");
  }

  @GetMapping("/pendientes")
  public List<HechoOutputDto> hechosPendientes(){
    return administradorService.getHechosPendientes();
  }
}

