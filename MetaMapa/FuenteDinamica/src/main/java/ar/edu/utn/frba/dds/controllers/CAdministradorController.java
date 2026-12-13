package ar.edu.utn.frba.dds.controllers;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.dtos.SugerenciaRequest;
import ar.edu.utn.frba.dds.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.dtos.outputs.HechosAceptadosDTO;
import ar.edu.utn.frba.dds.models.entities.EstadoRevisionHecho;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.Services.IAdministradorService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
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

  @PutMapping("/revisar/{id}/ACEPTADO_CON_SUGERENCIA")
  public ResponseEntity<String> aceptarConSugerencia(@PathVariable Long id, @RequestBody SugerenciaRequest request) {
    administradorService.revisarConSugerencia(id, request);
    return ResponseEntity.ok().build();
  }

  @PutMapping("/revisar/{id}/{estado}")
  public ResponseEntity<String> revisarHechoSinSugerencia(@PathVariable Long id, @PathVariable String estado) {
    Hecho hecho = administradorService.buscarHechoPorId(id);
    if (hecho == null) {
      return ResponseEntity.notFound().build();
    }

    EstadoRevisionHecho estadoEnum;
    try {
      estadoEnum = EstadoRevisionHecho.valueOf(estado.toUpperCase());
    } catch (Exception e) {
      return ResponseEntity.badRequest().body("Estado inválido");
    }

    administradorService.revisarHecho(hecho, estadoEnum);
    return ResponseEntity.ok("Revisión completada.");
  }

  @GetMapping("/pendientes")
  public List<HechoOutputDto> hechosPendientes(){
    return administradorService.getHechosPendientes();
  }

  @GetMapping("/aceptados")
  public List<HechosAceptadosDTO> hechosAcepatdos() {
      List<HechosAceptadosDTO> hechosAceptadosDTOS = administradorService.getHechosAceptados();
      log.debug("{}", hechosAceptadosDTOS);
      return hechosAceptadosDTOS; }
}

