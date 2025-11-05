package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.models.dtos.inputs.SolicitudInputDto;
import ar.edu.utn.frba.dds.models.impl.*;
import ar.edu.utn.frba.dds.services.impl.FuenteMetaMapaService;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping
public class FuenteMetaMapaController {

  private final FuenteMetaMapaService fuenteMetaMapaService;

  public FuenteMetaMapaController(FuenteMetaMapaService fuenteMetaMapaService) {
    this.fuenteMetaMapaService = fuenteMetaMapaService;
  }


  @GetMapping("/hechos")
  public List<Hecho> getAllHechos(
      @RequestParam(required = false) Categoria categoria,
      @RequestParam(required = false, name = "fecha_reporte_desde") LocalDate fechaReporteDesde,
      @RequestParam(required = false, name = "fecha_reporte_hasta") LocalDate fechaReporteHasta,
      @RequestParam(required = false, name = "fecha_acontecimiento_desde") LocalDate fechaAcontecimientoDesde,
      @RequestParam(required = false, name = "fecha_acontecimiento_hasta") LocalDate fechaAcontecimientoHasta,
      @RequestParam(required = false) String ubicacion
  ) {
    return fuenteMetaMapaService.getAllHechosFiltrados(categoria, fechaReporteDesde, fechaReporteHasta, fechaAcontecimientoDesde, fechaAcontecimientoHasta, ubicacion);

  }

  @GetMapping("/colecciones")
  public List<Coleccion> getAllColecciones() {
    return fuenteMetaMapaService.getAllColecciones();
  }

  @GetMapping("/colecciones/{id}/hechos")
  public List<Hecho> getHechosDeColeccion(
      @PathVariable("id") Long id,
      @RequestParam(required = false) Categoria categoria,
      @RequestParam(required = false, name = "fecha_reporte_desde") LocalDate fechaReporteDesde,
      @RequestParam(required = false, name = "fecha_reporte_hasta") LocalDate fechaReporteHasta,
      @RequestParam(required = false, name = "fecha_acontecimiento_desde") LocalDate fechaAcontecimientoDesde,
      @RequestParam(required = false, name = "fecha_acontecimiento_hasta") LocalDate fechaAcontecimientoHasta,
      @RequestParam(required = false) String ubicacion
  ) {
    return fuenteMetaMapaService.getHechosDeColeccionFiltrados(id, categoria, fechaReporteDesde, fechaReporteHasta, fechaAcontecimientoDesde, fechaAcontecimientoHasta, ubicacion);
  }

    @PostMapping("/solicitudes")
    public SolicitudInputDto crearSolicitudEliminacion(@RequestBody SolicitudInputDto dto) {
        SolicitudEliminacion solicitud = fuenteMetaMapaService.crearSolicitudEliminacion(dto);
        return new AdapterSolicitudInput().adapter(solicitud);
    }
}
