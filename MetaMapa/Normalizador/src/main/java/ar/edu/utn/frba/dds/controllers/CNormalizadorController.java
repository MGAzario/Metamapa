package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.dtos.DiccionarioOutputDTO;
import ar.edu.utn.frba.dds.models.entities.Diccionario;
import ar.edu.utn.frba.dds.models.repositories.IDiccionarioRepository;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/normalizador")
public class CNormalizadorController {
  private final IDiccionarioRepository repo;

  public CNormalizadorController(IDiccionarioRepository repo) {
    this.repo = repo;
  }

  @PostMapping(consumes = "application/json", produces = "application/json")
  public ResponseEntity<DiccionarioOutputDTO> crear(@RequestBody DiccionarioOutputDTO dto) {
    Diccionario entity = dtoToEntity(dto);
    Diccionario guardado = repo.save(entity);
    DiccionarioOutputDTO response = entityToDto(guardado);
    return ResponseEntity
        .created(URI.create("/api/normalizador/" + guardado.getId()))
        .body(response);
  }

  @PostMapping(value = "/batch", consumes = "application/json", produces = "application/json")
  public ResponseEntity<List<DiccionarioOutputDTO>> crearVarios(@RequestBody List<DiccionarioOutputDTO> dtos) {
    List<Diccionario> entities = dtos.stream().map(this::dtoToEntity).toList();
    List<Diccionario> guardados = repo.saveAll(entities);
    List<DiccionarioOutputDTO> responses = guardados.stream().map(this::entityToDto).toList();
    return ResponseEntity.status(HttpStatus.CREATED).body(responses);
  }

  @GetMapping(produces = "application/json")
  public List<DiccionarioOutputDTO> listar(@RequestParam(required = false) String tipo) {
    return repo.findAll().stream()
        .filter(e -> tipo == null || e.getTipo().equalsIgnoreCase(tipo))
        .map(this::entityToDto)
        .toList();
  }

  @PutMapping(value = "/{id}", consumes = "application/json", produces = "application/json")
  public ResponseEntity<DiccionarioOutputDTO> actualizar(
      @PathVariable Long id,
      @RequestBody DiccionarioOutputDTO dto) {

    return repo.findById(id)
        .map(e -> {
          e.setTipo(dto.getTipo());
          e.setVariante(dto.getVariante());
          e.setValorNormalizado(dto.getValorNormalizado());
          Diccionario guardado = repo.save(e);
          return ResponseEntity.ok(entityToDto(guardado));
        })
        .orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    if (repo.existsById(id)) {
      repo.deleteById(id);
      return ResponseEntity.noContent().build();
    }
    return ResponseEntity.notFound().build();
  }

  // ----- Métodos auxiliares de conversión -----
  private Diccionario dtoToEntity(DiccionarioOutputDTO dto) {
    Diccionario entity = new Diccionario();
    entity.setTipo(dto.getTipo());
    entity.setVariante(dto.getVariante());
    entity.setValorNormalizado(dto.getValorNormalizado());

    return entity;
  }

  private DiccionarioOutputDTO entityToDto(Diccionario entity) {
    DiccionarioOutputDTO dto = new DiccionarioOutputDTO();
    dto.setTipo(entity.getTipo());
    dto.setVariante(entity.getVariante());
    dto.setValorNormalizado(entity.getValorNormalizado());

    return dto;
  }
}
