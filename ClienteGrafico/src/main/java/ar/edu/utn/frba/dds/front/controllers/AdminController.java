package ar.edu.utn.frba.dds.front.controllers;

import ar.edu.utn.frba.dds.front.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.front.models.dto.ColeccionForm;
import ar.edu.utn.frba.dds.front.models.dto.SolicitudEliminacionDTO;
import ar.edu.utn.frba.dds.front.models.dto.SugerenciaRequest;
import ar.edu.utn.frba.dds.front.services.AdminService;
import ar.edu.utn.frba.dds.front.services.HechosService;
import ar.edu.utn.frba.dds.front.services.TaskStatusManager;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/admin")
public class AdminController {

    AdminService adminService;
    HechosService hechosService;
    TaskStatusManager taskStatusManager;

    public AdminController(AdminService adminService,
                            HechosService hechosService,
                           TaskStatusManager taskStatusManager) {
        this.adminService = adminService;
        this.hechosService = hechosService;
        this.taskStatusManager = taskStatusManager;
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
    @ResponseBody // Agregado para que fetch reciba JSON o 200 OK, no HTML
    public ResponseEntity<?> gestionarHecho(@PathVariable Long id, @PathVariable String estado) {
        hechosService.gestionarHechos(id, estado);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/hecho/{id}/ACEPTADO_CON_SUGERENCIA")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @ResponseBody
    public ResponseEntity<?> aceptarConSugerencia( @PathVariable Long id, @RequestBody SugerenciaRequest texto) {
        String sugerenciaTexto = texto.getTexto();

        // 🌟 LÍNEA DE PRUEBA 🌟
        System.out.println("✅ SUGERENCIA RECIBIDA EN CONTROLLER: " + sugerenciaTexto);
        // ----------------------

        if (sugerenciaTexto == null || sugerenciaTexto.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("El texto de la sugerencia es obligatorio");
        }

        try {
            adminService.aceptarConSugerencia(id, sugerenciaTexto);
            return ResponseEntity.ok().body("Hecho aceptado con sugerencia correctamente.");
        } catch (Exception e) {

            // 🌟 LÍNEA DE PRUEBA 🌟
            System.err.println("Error llamando al servicio externo: " + e.getMessage());

            return ResponseEntity.status(500).body("Error al comunicarse con el servicio externo: " + e.getMessage());
        }
    }



    @PostMapping("/importar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @ResponseBody
    public ResponseEntity<?> importar(
            @RequestParam("archivoCSV") MultipartFile file,
            HttpSession session) throws IOException {

        String taskId = UUID.randomUUID().toString();

        byte[] bytes = file.getBytes();
        String nombre = file.getOriginalFilename();
        String accessToken = (String) session.getAttribute("accessToken");

        if (accessToken == null) {
            return ResponseEntity.status(401).body(Map.of("error", "No hay sesión activa"));
        }

        adminService.importarAsync(taskId, bytes, nombre, accessToken);

        return ResponseEntity.ok(Map.of("taskId", taskId));
    }

    @GetMapping("/status/{taskId}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @ResponseBody
    public ResponseEntity<?> checkStatus(@PathVariable String taskId) {
        // Usamos el taskStatusManager que inyectaste en el constructor
        return ResponseEntity.ok(taskStatusManager.getStatus(taskId));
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
