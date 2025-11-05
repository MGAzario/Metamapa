package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.services.impl.CHechoService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hechos")
public class CHechoController {
  private final CHechoService hechoService;

  public CHechoController(CHechoService hechoService) {
    this.hechoService = hechoService;
  }

  @GetMapping
  public List<Hecho> listarHechos() {
    return hechoService.listarHechos();
  }

  @GetMapping("/{id}")
  public ResponseEntity<Hecho> buscarPorId(@PathVariable Long id) {
    return hechoService.buscarPorId(id)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<Hecho> crearHecho(@RequestBody Hecho hecho) {
    Hecho hechoGuardado = hechoService.guardarHecho(hecho);
    return ResponseEntity.status(201).body(hechoGuardado);
  }
}
