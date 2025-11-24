package ar.edu.utn.frba.dds.front.controllers;


import ar.edu.utn.frba.dds.front.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.front.models.dto.HechoDTO;
import ar.edu.utn.frba.dds.front.models.dto.HechoFiltro;
import ar.edu.utn.frba.dds.front.services.ColeccionService;
import ar.edu.utn.frba.dds.front.services.HechosService;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/public")
@RequiredArgsConstructor
public class PublicController {
  private final ColeccionService coleccionService;
  private final HechosService hechosService;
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
          @RequestParam(required = false) String modo,

          @RequestParam(required = false) LocalDate desde,
          @RequestParam(required = false) LocalDate hasta,
          @RequestParam(required = false) Long catId,
          @RequestParam(required = false) String catNombre,
          @RequestParam(required = false) Long fuenteId,
          @RequestParam(required = false) String fuenteNombre,
          @RequestParam(required = false) String ubicTxt,
          @RequestParam(required = false) Double lat,
          @RequestParam(required = false) Double lon,
          @RequestParam(required = false) Double radioKm
  ) {
    int pageSize = 10;
    String modoNav = (modo != null) ? modo : "irrestricto";

    HechoFiltro filtro = new HechoFiltro();
    filtro.setDesde(desde);
    filtro.setHasta(hasta);
    filtro.setCatId(catId);
    filtro.setCatNombre(nvlBlank(catNombre));
    filtro.setFuenteId(fuenteId);
    filtro.setFuenteNombre(nvlBlank(fuenteNombre));
    filtro.setUbicTxt(nvlBlank(ubicTxt));
    filtro.setLat(lat);
    filtro.setLon(lon);
    filtro.setRadioKm(radioKm);

    Page<HechoDTO> hechosPage = hechosService.listarHechos(page, pageSize, handle, modoNav, filtro);

    List<String> categoriasDisponibles = hechosService.obtenerNombresCategorias();

    model.addAttribute("titulo", "Listado de hechos");
    model.addAttribute("hechosPage", hechosPage);
    model.addAttribute("handle", handle);
    model.addAttribute("modoNavegacionActual", modoNav);
    model.addAttribute("filtro", filtro);

    model.addAttribute("categoriasDisponibles", categoriasDisponibles);
    return "publico/listadoHechos";
  }


  private static LocalDate parseDate(Object v){ return v==null? null : LocalDate.parse(v.toString()); }
  private static Long parseLong(Object v){ return v==null? null : Long.valueOf(v.toString()); }
  private static Double parseDouble(Object v){ return v==null? null : Double.valueOf(v.toString()); }
}
