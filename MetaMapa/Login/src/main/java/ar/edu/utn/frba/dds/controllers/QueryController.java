package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.services.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/query")
@RequiredArgsConstructor
public class QueryController {
  private final UsuarioService usuarioService;

  @GetMapping("/getID/{usuario}")
  public ResponseEntity<Long> getIdUsuario(@PathVariable("usuario") String usuario){
    try {
      return ResponseEntity.status(HttpStatus.OK).body(usuarioService.obtenerIdUsuario(usuario));
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
}
