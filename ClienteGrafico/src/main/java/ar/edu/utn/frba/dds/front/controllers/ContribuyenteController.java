package ar.edu.utn.frba.dds.front.controllers;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.front.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.front.models.dto.HechoDTO;
import ar.edu.utn.frba.dds.front.models.dto.HechoForm;
import ar.edu.utn.frba.dds.front.services.ColeccionService;
import ar.edu.utn.frba.dds.front.services.ContribuyenteService;
import ar.edu.utn.frba.dds.front.services.HechosService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/contribuyente")
public class ContribuyenteController {
    private final ContribuyenteService contribuyenteService;
    private final ColeccionService coleccionService;
    private final HechosService hechosService;

    public ContribuyenteController(ContribuyenteService contribuyenteService,
                                   ColeccionService coleccionService,
                                   HechosService hechosService) {
        this.contribuyenteService = contribuyenteService;
        this.coleccionService = coleccionService;
        this.hechosService = hechosService;
    }
    @GetMapping("/cargarHechos")
    //@PreAuthorize("hasAnyRole('CONTRIBUYENTE','ADMINISTRADOR')")
    public String cargarHechos(Model model){
        model.addAttribute("titulo","Cargar Hechos");
        model.addAttribute("categorias", contribuyenteService.obtenerCategorias());
        model.addAttribute("hechoForm", new HechoForm());
        return "contribuyente/formularioCargaDeHechos";
    }

    @PostMapping("/cargar")
    //@PreAuthorize("hasAnyRole('CONTRIBUYENTE','ADMINISTRADOR')")
    public String guardarHecho(@ModelAttribute HechoForm hechoForm,
                               @RequestParam("archivoMultimedia") MultipartFile archivo) throws IOException {
      Authentication auth = SecurityContextHolder.getContext().getAuthentication();
      String username = auth.getName();
      contribuyenteService.guardarHecho(hechoForm,username);
        return "redirect:/";
    }

    @GetMapping("/hechos")
    @PreAuthorize("hasAnyRole('CONTRIBUYENTE','ADMINISTRADOR')")
    public String hechos(Model model){
      Authentication auth = SecurityContextHolder.getContext().getAuthentication();

      String username = auth.getName();

      model.addAttribute("titulo","Hechos");
        List<HechoDTO> hechos = contribuyenteService.obtenerHechosDelUsuario(username);
        model.addAttribute("hechos", hechos);
        return "contribuyente/misHechosContribuyente";
    }


  @PostMapping("/hechos/{id}/editar")
  @PreAuthorize("hasAnyRole('CONTRIBUYENTE')")
  @ResponseBody
  public ResponseEntity<String> editarHecho(
      @PathVariable Long id,
      @RequestBody HechoDTO hechoEditado) {

    boolean resultado = contribuyenteService.editarHecho(id, hechoEditado);
    if (resultado) {
      return ResponseEntity.ok("Hecho editado correctamente");
    } else {
      return ResponseEntity.badRequest().body("No se pudo editar el hecho");
    }
  }

    @PostMapping("/solicitarEliminacion/{idHecho}")
    @ResponseBody
    public ResponseEntity<String> solicitarEliminacion(
            @PathVariable Long idHecho,
            @RequestBody Map<String, String> body) {
        try {
            String fundamento = body.get("fundamento");
            contribuyenteService.enviarSolicitud(idHecho, fundamento);
            return ResponseEntity.ok("Solicitud enviada correctamente.");
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al enviar la solicitud.");
        }
    }

}
