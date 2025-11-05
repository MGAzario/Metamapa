package ar.edu.utn.frba.dds.front.controllers;

import ar.edu.utn.frba.dds.front.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.front.models.dto.ColeccionForm;
import ar.edu.utn.frba.dds.front.models.dto.SolicitudEliminacionDTO;
import ar.edu.utn.frba.dds.front.services.AdminService;
import ar.edu.utn.frba.dds.front.services.HechosService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Controller
@RequestMapping("/admin")
public class AdminController {

    AdminService adminService;
    HechosService hechosService;

    public AdminController(AdminService adminService,
    HechosService hechosService) {
        this.adminService = adminService;
        this.hechosService = hechosService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String admin(Model model) {
        model.addAttribute("titulo", "Panel De Control");
        //TODO crear estos metodos y probar si funca
        //model.addAttribute("hechos", adminService.obtenerHechos().size());
        //model.addAttribute("colecciones", adminService.obtenerColecciones().size());
        model.addAttribute("solicitudes", adminService.obtenerSolicitudes());
        model.addAttribute("cantSolicitudes", adminService.obtenerSolicitudes().size());
        //model.addAttribute("usuarios", adminService.obtenerUsuarios().size());
        return "admin/panelDeControlAdmin";
    }

    @GetMapping("/actividad")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String actividadAdmin(Model model) {
        model.addAttribute("titulo", "Actividad");
        return "admin/actividadAdmin";
    }

    @GetMapping("/gestionarColecciones")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String gestionarColecciones(Model model) {
        model.addAttribute("criterios", adminService.obtenerCriterios());
        model.addAttribute("categorias", adminService.obtenerCategorias());
        model.addAttribute("ubicaciones", adminService.obtenerUbicaciones());
        model.addAttribute("fuentes", adminService.obtenerFuentes());
        model.addAttribute("colecciones", adminService.obtenerColecciones());
        model.addAttribute("coleccionForm", new ColeccionForm());
        model.addAttribute("coleccionDTO", new ColeccionDTO());
        model.addAttribute("titulo", "Gestion De Colecciones");
        return "admin/gestionDeColeccionesAdmin";
    }


    @PostMapping("/crearColeccion")
    @PreAuthorize("hasRole('ADMINSTRADOR')")
    public String guardarColeccion(@ModelAttribute("coleccionForm") ColeccionForm form) {
        System.out.println(form);
        adminService.crearColeccion(form);
        return "redirect:gestionarColecciones";
    }


    @PostMapping("/eliminar/coleccion")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String eliminarColeccion(@RequestParam String handle) {
        System.out.println("Handle" + handle);
        adminService.eliminarColeccion(handle);
        return "redirect:../gestionarColecciones";
    }

    @PostMapping("/editar/coleccion")
    public String editarColeccion(@ModelAttribute("coleccionForm") ColeccionForm form) {
        System.out.println("Form" + form);
        adminService.editarColeccion(form);
        return "redirect:../gestionarColecciones";
    }


    @GetMapping("/gestionarHechos")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String gestionarHechos(Model model) {
        model.addAttribute("titulo", "Gestión De Hechos");
        model.addAttribute("hechosPendientes", hechosService.obtenerHechosPendientes());
        return "admin/gestionDeHechosAdmin";
    }

    @PostMapping("/hecho/{id}/{estado}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String gestionarHecho(Model model,
                                 @PathVariable Long id,
                                 @PathVariable String estado) {
        System.out.println("id" + id);
        System.out.println("estado" + estado);
        hechosService.gestionarHechos(id, estado);
        return "redirect:../ggestionDeHechosAdmin";
    }



    @PostMapping("/importar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String importar(
            @RequestParam("archivoCSV") MultipartFile archivoCSV,
            Model model) throws IOException {
        try {
            model.addAttribute("extraJs", "<script src='/js/importando.js'></script>");
            adminService.importar(archivoCSV);
            model.addAttribute("message", "Archivo importado correctamente");
        } catch (Exception e) {
            model.addAttribute("message", "Error al importar archivo: " + e.getMessage());
        }

        return "admin/gestionDeHechosAdmin"; // Página que querés mostrar después de subir el archivo
    }

    @GetMapping("/actualizar")
    public String actualizar(Model model) {
        adminService.actualizarFuentes();

        return "admin/gestionDeHechosAdmin";
    }

    @GetMapping("/gestionarSolicitudes/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String verSolicitud(@PathVariable Long id, Model model) {
        SolicitudEliminacionDTO solicitud = adminService.obtenerSolicitudPorId(id);
        model.addAttribute("solicitud", solicitud);
        model.addAttribute("titulo", "Solicitud #" + id);
        return "admin/gestionDeSolicitudesAdmin";
    }

    @PostMapping("/solicitudes/{id}/procesar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @ResponseBody
    public ResponseEntity<String> procesarSolicitud(
            @PathVariable Long id,
            @RequestParam("accion") String accion) {
        boolean resultado = adminService.procesarSolicitud(id, accion);
        if (resultado) {
            String mensaje = accion.equals("aprobar") ?
                    "Solicitud aprobada correctamente" :
                    "Solicitud rechazada correctamente";
            return ResponseEntity.ok(mensaje);
        } else {
            return ResponseEntity.badRequest().body("Error al procesar la solicitud");
        }
    }


}
