package ar.edu.utn.frba.dds.front.controllers;


import ar.edu.utn.frba.dds.front.models.dto.SolicitudEliminacionDTO;
import ar.edu.utn.frba.dds.front.services.AdminService;
import ar.edu.utn.frba.dds.front.services.HechosService;
import ar.edu.utn.frba.dds.front.services.ColeccionService;
import ar.edu.utn.frba.dds.front.services.ContribuyenteService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class ActividadController {

    private final AdminService adminService;
    private final HechosService hechosService;
    private final ColeccionService coleccionService;
    private final ContribuyenteService contribuyenteService;

    public ActividadController(AdminService adminService,
                                    HechosService hechosService,
                                    ColeccionService coleccionService,
                                    ContribuyenteService contribuyenteService) {
        this.adminService = adminService;
        this.hechosService = hechosService;
        this.coleccionService = coleccionService;
        this.contribuyenteService = contribuyenteService;
    }

    @GetMapping("/actividad")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String actividadAdmin(Model model) {

        List<SolicitudEliminacionDTO> solicitudes = adminService.obtenerSolicitudes();

        long total      = solicitudes.size();
        long aprobadas  = solicitudes.stream().filter(s -> "APROBADA".equalsIgnoreCase(s.getEstadoSolicitud())).count();
        long rechazadas = solicitudes.stream().filter(s -> "RECHAZADA".equalsIgnoreCase(s.getEstadoSolicitud())).count();
        long pendientes = solicitudes.stream().filter(s -> "PENDIENTE".equalsIgnoreCase(s.getEstadoSolicitud())).count();
        long resueltas  = aprobadas + rechazadas;

        int pctAprobadas  = total > 0 ? (int) Math.round(aprobadas  * 100.0 / total) : 0;
        int pctRechazadas = total > 0 ? (int) Math.round(rechazadas * 100.0 / total) : 0;

        model.addAttribute("totalSolicitudes", total);
        model.addAttribute("pendientes", pendientes);
        model.addAttribute("resueltas", resueltas);
        model.addAttribute("aprobadas", aprobadas);
        model.addAttribute("rechazadas", rechazadas);
        model.addAttribute("pctAprobadas", pctAprobadas);
        model.addAttribute("pctRechazadas", pctRechazadas);

        Long cantHechos         = hechosService.obtenerCantidadHechos();
        Long cantColecciones    = coleccionService.obtenerCantColecciones();
        Long cantContribuyentes = contribuyenteService.cantContribuyentes();

        model.addAttribute("cantHechos", cantHechos != null ? cantHechos : 0L);
        model.addAttribute("cantColecciones", cantColecciones != null ? cantColecciones : 0L);
        model.addAttribute("contribuyentesActivos", cantContribuyentes != null ? cantContribuyentes : 0L);

        long hechosPromedio = (cantContribuyentes != null && cantContribuyentes > 0)
                ? Math.round((double) (cantHechos != null ? cantHechos : 0L) / cantContribuyentes)
                : 0;
        model.addAttribute("hechosPromedio", hechosPromedio);

        model.addAttribute("titulo", "Actividad");
        return "admin/actividadAdmin";
    }
}
