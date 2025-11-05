package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.models.entities.Diccionario;
import ar.edu.utn.frba.dds.models.repositories.IDiccionarioRepository;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/diccionario")
public class CDiccionarioController {

  private final IDiccionarioRepository diccionarioRepo;

  public CDiccionarioController(IDiccionarioRepository diccionarioRepo) {
    this.diccionarioRepo = diccionarioRepo;
  }

  @GetMapping
  public List<Diccionario> listarDiccionario() {
    return diccionarioRepo.findAll();
  }

  @PostMapping
  public ResponseEntity<Diccionario> agregarEntrada(@RequestBody Diccionario entrada) {
    Diccionario guardado = diccionarioRepo.save(entrada);
    return ResponseEntity.ok(guardado);
  }

  @GetMapping("/{tipo}/{variante}")
  public ResponseEntity<Diccionario> buscarPorTipoYVariante(
      @PathVariable String tipo,
      @PathVariable String variante) {
        return diccionarioRepo.findByTipoAndVarianteIgnoreCase(tipo, variante)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
      }
}
