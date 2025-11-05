package ar.edu.utn.frba.dds.front.controllers;

import ar.edu.utn.frba.dds.front.services.ColeccionService;
import ar.edu.utn.frba.dds.front.services.HechosService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@AllArgsConstructor
public class HomeController {
    //TODO: PEDIRLE AL AGREGADOR TODOS LOS HECHOS QUE TIENE QUE MOSTRAR (NOMBRE Y COORDENADA)
    HechosService hechosService;
    ColeccionService coleccionesService;
    @GetMapping("/")
    public String home(Model model, Authentication authentication){
        model.addAttribute("titulo", "MetaMapa - Inicio");
        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
        }
        model.addAttribute("coleccionesDestacadas", coleccionesService.obtenerColeccionesRandom());
        model.addAttribute("titulo", "MetaMapa - Inicio");
        model.addAttribute("hechosMapa", hechosService.obtenerHechosRandom());
        System.out.println("hechosMapa"+hechosService.obtenerHechosRandom());
        return "landing/home"; // busca en templates/landing/home.html
    }

    @GetMapping("/politicas")
    public String politicas(Model model) { return "landing/infoLegalYPrivacidad"; }

//    @GetMapping("/colecciones")
//    public String colecciones(
//        Model model,
//        @RequestParam(defaultValue = "0") int page,
//        @RequestParam(defaultValue = "10") int pageSize
//    ) {
//        // 1. OBTENEMOS LOS DATOS DE LA PAGINACIÓN DESDE EL SERVICE
//        Page<?> coleccionesPage = coleccionService.listarColecciones(page, pageSize);
//
//        // 2. AGREGAMOS EL OBJETO PAGE AL MODEL
//        model.addAttribute("coleccionesPage", coleccionesPage);
//        model.addAttribute("titulo", "Listado de Colecciones");
//
//        // 3. RETORNAMOS LA VISTA
//        return "landing/listadoColecciones"; // Retorna tu fragmento listadoColecciones.html
//    }
}

