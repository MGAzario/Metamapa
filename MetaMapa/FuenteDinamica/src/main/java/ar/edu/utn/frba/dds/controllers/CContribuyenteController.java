package ar.edu.utn.frba.dds.controllers;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.Services.IContribuyenteService;
import ar.edu.utn.frba.dds.dtos.HechoDTO;
import ar.edu.utn.frba.dds.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.models.entities.Contenido;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/contribuyente")
@RequiredArgsConstructor
public class CContribuyenteController {
  @Autowired
  private final IContribuyenteService contribuyenteService;

  @PostMapping
  public ResponseEntity<String> subirHecho(
      @RequestBody HechoDTO hecho,
      @RequestParam Contenido tipo
  ) {
    contribuyenteService.subirHecho(hecho, tipo);
    return ResponseEntity.ok("Hecho subido correctamente.");
  }

  @PutMapping("/{id}")
  public ResponseEntity<String> editarHecho(@PathVariable Long id, @RequestBody HechoDTO hechoModificado) {
    log.debug("{}", hechoModificado);
    Hecho original = contribuyenteService.buscarHechoPorId(id);
    if (original == null) {
      return ResponseEntity.notFound().build();
    }
    contribuyenteService.editarHecho(original, hechoModificado);
    return ResponseEntity.ok("Hecho editado.");
  }

  @GetMapping("/hechos/{usuario}")
  public ResponseEntity<List<HechoOutputDto>> obtenerHechosUsuario(@PathVariable Long usuario) {
    List<HechoOutputDto> hechos = contribuyenteService.buscarHechosPorId(usuario);
    if (hechos == null) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(hechos);
  }

  @GetMapping("/cantcontribuyentes")
  public Long cantContribuyentes() {

    return contribuyenteService.getcantcontribuyentes();
  }
}
