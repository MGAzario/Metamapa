  package ar.edu.utn.frba.dds.controllers;

  import ar.edu.utn.frba.dds.dtos.PaginacionRequest;
  import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoDTO;
  import ar.edu.utn.frba.dds.dtos.request.SolicitudEliminacionDTO;
  import ar.edu.utn.frba.dds.dtos.response.ColeccionOutputDTO;
  import ar.edu.utn.frba.dds.dtos.response.HechoOutputDTO;
  import ar.edu.utn.frba.dds.dtos.request.FiltroHechosDTO;
  import ar.edu.utn.frba.dds.dtos.response.HechosPageResponse;
  import ar.edu.utn.frba.dds.models.entity.Coleccion;
  import ar.edu.utn.frba.dds.models.entity.Hecho;
  import ar.edu.utn.frba.dds.services.IColeccionesService;
  import ar.edu.utn.frba.dds.services.IHechosService;
  import ar.edu.utn.frba.dds.services.ISolicitudEliminacionService;
  import ar.edu.utn.frba.dds.models.entity.ModoNavegacion;
  import jakarta.validation.Valid;
  import lombok.RequiredArgsConstructor;
  import org.springframework.data.domain.PageRequest;
  import org.springframework.http.HttpStatus;
  import org.springframework.http.ResponseEntity;
  import org.springframework.security.access.prepost.PreAuthorize;
  import org.springframework.validation.annotation.Validated;
  import org.springframework.web.bind.annotation.*;

  import java.util.List;
  import java.util.Locale;
  import java.util.Set;
  import java.util.function.Predicate;

@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
@Validated
public class PublicController {

    private final IColeccionesService coleccionesService;
    private final ISolicitudEliminacionService solicitudEliminacionService;
    private final IHechosService hechosService;


    @PostMapping("/listar_colecciones")
    public ResponseEntity<List<ColeccionOutputDTO>> listarColecciones(@RequestBody List<Integer> pagina) {
        return ResponseEntity.ok(coleccionesService.obtenerPagina(PageRequest.of(pagina.get(0), pagina.get(1))));
    }

    @PostMapping("/hechos")
    @PreAuthorize("permitAll()")
    public ResponseEntity<HechosPageResponse> obtenerHechosDeColeccion (@RequestBody PaginacionRequest paginacionRequest) {

      HechosPageResponse response = coleccionesService.obtenerHechos(paginacionRequest);
      return ResponseEntity.ok(response);
    }

  @GetMapping("/hechosRandom")
  @PreAuthorize("permitAll()")
  public ResponseEntity<List<HechoDTO>> obtenerHechosRandom() {
    List<HechoDTO> hechos = coleccionesService.obtenerHechosRandom(100);
    return ResponseEntity.ok(hechos);
  }
  
  @GetMapping("/coleccionRandom")
  public ResponseEntity<List<ColeccionOutputDTO>> obtenerColeccionRandom() {
      return ResponseEntity.ok(coleccionesService.obtenerColeccionRandom(10));
  }

    // ESTO VA A PASAR A DINAMICA
    @PostMapping("/solicitudes")
    public ResponseEntity<Void> crearSolicitud(@RequestBody @Valid SolicitudEliminacionDTO dto) {
        solicitudEliminacionService.crearSolicitud(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

  @GetMapping("/hechosU/{usuario}")
  @PreAuthorize("permitAll()")
  public List<HechoOutputDTO> obtenerHechos(@PathVariable Long usuario){
    return hechosService.obtenerHechosDeUsuario(usuario);
  }

    @GetMapping("/cantHechos")
    public Long obtenerCantHechos()
    {
        return hechosService.obtenerCantHechos();
    }
    @GetMapping("/cantColecciones")
    public Long obtenerCantColecciones()
    {
        return coleccionesService.obtenerCantColecciones();
    }

    private Predicate<HechoOutputDTO> buildPredicate(Set<FiltroHechosDTO> filtros) {
        return h -> true; // placeholder
    }
}
