package ar.edu.utn.frba.dds.controllers;

import lombok.extern.slf4j.Slf4j;


import ar.edu.utn.frba.dds.dtos.request.*;
import ar.edu.utn.frba.dds.dtos.response.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.dtos.response.HechoOutputDTO;
import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.services.IColeccionesService;
import ar.edu.utn.frba.dds.services.IHechosService;
import ar.edu.utn.frba.dds.services.ISolicitudEliminacionService;
import ar.edu.utn.frba.dds.models.entity.ModoNavegacion;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final IColeccionesService coleccionesService;
    private final IHechosService hechosService;
    private final ISolicitudEliminacionService solicitudesService;
    private final IFuenteRepository fuentesRepository;

    // ---------- Colecciones ----------
    @Transactional
    @PostMapping("/create")
    public ResponseEntity<ColeccionOutputDTO> crearColeccion(@RequestBody ColeccionForm criterioSeleccionado) {
        ColeccionOutputDTO out = coleccionesService.crearColeccion(criterioSeleccionado);
        return ResponseEntity.status(HttpStatus.CREATED).body(out);
    }

    @GetMapping("/listar_colecciones")
    public ResponseEntity<Set<ColeccionOutputDTO>> listarColecciones() {
        return ResponseEntity.ok(coleccionesService.obtenerTodas());
    }

    @Transactional
    @PutMapping("/update")
    public ResponseEntity<?> actualizarColeccion(@RequestBody ColeccionForm dto) {
        try{
            ColeccionForm actualizada = coleccionesService.actualizarColeccion(dto);
            return ResponseEntity.ok(actualizada);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional
    @DeleteMapping("/delete/{handle}")
    public ResponseEntity<?> eliminarColeccion(@PathVariable String handle) {
        log.debug("Eliminando el coleccion " + handle);
      try {
          log.debug("Eliminando el coleccion " + handle);
        coleccionesService.eliminarColeccion(handle);
        return ResponseEntity.ok().build();
      } catch (jakarta.persistence.EntityNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
      } catch (org.springframework.dao.DataIntegrityViolationException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body("No se puede eliminar: la colección tiene referencias.");
      }
    }

    // ---------- Agregación / Importación ----------
    /*
    @PostMapping("/coleccion/{handle}/importar")
    public ResponseEntity<?> importarHechos(@PathVariable String handle) {
        try {
            String hayHechos = hechosService.importarDeColeccion(handle);
            log.debug("{}", hayHechos);
            return ResponseEntity.ok("Hechos importados correctamente");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error importando hechos: " + e.getMessage());
        }
    }
*/
    // ---------- Navegación por colección (modo irrestricto/curado) ----------
    /*
    @GetMapping("/coleccion/hechos/{handle}")
    public ResponseEntity<Set<HechoOutputDTO>> obtenerHechos(
            @PathVariable String handle,
            @RequestParam(name = "modo", required = false, defaultValue = "IRRESTRICTA") String modo
    ) {
        ModoNavegacion m;
        try {
            m = ModoNavegacion.valueOf(modo.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(coleccionesService.obtenerHechos(handle, m));
    }
    */

    /*
    @Transactional
    @PutMapping("/coleccion/algoritmo/{handle}")
    public ResponseEntity<?> algoritmoColeccion(
            @PathVariable String handle,
            @RequestBody AlgoritmoInputDTO request
    ) {
        ColeccionOutputDTO out = coleccionesService.cambiarAlgoritmo(handle, request.getAlgoritmo());
        return ResponseEntity.ok(out);
    }
    @Transactional
    @PostMapping("/coleccion/hechos_filtrados/{handle}")
    public ResponseEntity<Set<HechoOutputDTO>> obtenerHechosFiltrados(
            @PathVariable String handle,
            @RequestParam(name = "modo", defaultValue = "IRRESTRICTA") String modo,
            @RequestBody Set<FiltroHechosDTO> filtros
    ) {
        ModoNavegacion m = ModoNavegacion.valueOf(modo.toUpperCase(Locale.ROOT));
        return ResponseEntity.ok(coleccionesService.obtenerHechosFiltrados(handle, m, filtros));
    }
*/
    // ---------- Gestión de solicitudes de eliminación ----------

    @GetMapping("/solicitudes/pendientes")
    public ResponseEntity<List<SolicitudEliminacionDTO>> listarSolicitudesPendientes() {
        return ResponseEntity.ok(solicitudesService.obtenerPendientes());
    }

    @PutMapping("/solicitudes/{id}/procesar")
    public ResponseEntity<Void> procesarSolicitud(@PathVariable Long id,
                                                  @RequestParam String accion) {
        if ("aprobar".equalsIgnoreCase(accion)) {
            solicitudesService.aprobar(id);
        } else if ("rechazar".equalsIgnoreCase(accion)) {
            solicitudesService.rechazar(id);
        } else {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok().build();
    }


    @GetMapping("/gestionarSolicitudes/{id}")
    public ResponseEntity<SolicitudEliminacionDTO> obtenerSolicitud(@PathVariable Long id) {
        return ResponseEntity.ok(solicitudesService.obtenerPorId(id));
    }

    //---------- Lista hechos de persistencia ----------
    /*
    @GetMapping("/hechos")
    public ResponseEntity<List<Hecho>> listarHechos() {
        return ResponseEntity.ok(hechosService.buscarTodos());
    }
    */
    //---------- Gestión de Fuentes ----------
    @Transactional
    @PostMapping("/coleccion/{handle}/fuentes")
    public ResponseEntity<?> agregarFuente(@PathVariable String handle, @RequestBody FuenteRefDTO req) {
        Optional<Fuente> opt = fuentesRepository.findById(req.fuenteId);
        if (opt.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Fuente no encontrada: " + req.fuenteId);

        coleccionesService.agregarFuente(handle, opt.get());
        return ResponseEntity.ok().build();
    }
    @Transactional
    @DeleteMapping("/coleccion/{handle}/fuentes/{fuenteId}")
    public ResponseEntity<?> quitarFuente(@PathVariable String handle, @PathVariable Long fuenteId) {
        coleccionesService.quitarFuente(handle, fuenteId);
        return ResponseEntity.ok().build();
    }


}