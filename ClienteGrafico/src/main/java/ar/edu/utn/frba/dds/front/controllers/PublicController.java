package ar.edu.utn.frba.dds.front.controllers;


import ar.edu.utn.frba.dds.front.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.front.models.dto.FiltroHechosRequest;
import ar.edu.utn.frba.dds.front.models.dto.HechoDTO;
import ar.edu.utn.frba.dds.front.models.dto.HechoFiltro;
import ar.edu.utn.frba.dds.front.services.ColeccionService;
import ar.edu.utn.frba.dds.front.services.ContribuyenteService;
import ar.edu.utn.frba.dds.front.services.HechosService;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/public")
@RequiredArgsConstructor
public class PublicController {
  private final ColeccionService coleccionService;
  private final HechosService hechosService;
    private final ContribuyenteService contribuyenteService;

    @GetMapping("/coleccion")
  public String listarColecciones(
      @RequestParam(defaultValue = "0") int page,
      Model model) {
    int pageSize = 10;
    model.addAttribute("titulo","Listado de Colecciones");

    Page<ColeccionDTO> coleccionesPage = coleccionService.listarColecciones(page, pageSize);
    model.addAttribute("coleccionesPage", coleccionesPage);
    return "publico/listadoColecciones";
  }

  private static String nvlBlank(String s){ return (s==null || s.isBlank()) ? null : s; }

    @GetMapping("/listarHechos")
    public String listarHechos(
            Model model,
            @RequestParam String handle,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "irrestricto") String modo,
            @ModelAttribute HechoFiltro filtro // Spring llenará esto con los params del GET
    ) {
        int pageSize = 10;

        // Llamada al servicio pasando el filtro
        Page<HechoDTO> hechosPage = hechosService.listarHechos(page, pageSize, handle, modo, filtro);

        model.addAttribute("hechosPage", hechosPage);
        model.addAttribute("handle", handle);
        model.addAttribute("modoNavegacionActual", modo);
        model.addAttribute("filtro", filtro);

        // Cargar listas para los selects
        model.addAttribute("categorias", contribuyenteService.obtenerCategorias()); // Devuelve List<String>
        model.addAttribute("fuentes", contribuyenteService.obtenerFuentes());       // Devuelve List<Fuente> (Entities)

        return "publico/listadoHechos";
    }


    @PostMapping("/listarHechos")
    @ResponseBody
    public ResponseEntity<?> listarHechosJson(@RequestBody FiltroHechosRequest request) {

        HechoFiltro filtro = (HechoFiltro) request;

        Page<HechoDTO> page = hechosService.listarHechos(
                request.getPage(),
                request.getPageSize(),
                request.getHandle(),
                request.getModoNavegacion(),
                filtro
        );

        Map<String, Object> response = new HashMap<>();
        response.put("hechos", page.getContent());
        response.put("totalPage", page.getTotalPages());
        response.put("totalElements", page.getTotalElements());

        return ResponseEntity.ok(response);
    }

  private static LocalDate parseDate(Object v){ return v==null? null : LocalDate.parse(v.toString()); }
  private static Long parseLong(Object v){ return v==null? null : Long.valueOf(v.toString()); }
  private static Double parseDouble(Object v){ return v==null? null : Double.valueOf(v.toString()); }
}
