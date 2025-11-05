package ar.edu.utn.frba.dds.front.services;

import ar.edu.utn.frba.dds.front.models.dto.*;
import ar.edu.utn.frba.dds.front.services.internal.WebApiCallerService;

import java.time.LocalDate;
import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class ContribuyenteService {
    private final WebApiCallerService webApiCallerService;
    private final String agregador;
    private final String fuenteDinamica;
    private final String appUsuario;

    public ContribuyenteService(WebApiCallerService webApiCallerService,
                                @Value("${dinamica}") String fuenteDinamica,
                                @Value("${agregador}") String agregador,
                                @Value("${auth.service.url}") String appUsuario)  {
        this.webApiCallerService = webApiCallerService;
        this.fuenteDinamica = fuenteDinamica;
        this.agregador = agregador;
        this.appUsuario = appUsuario;
    }

    public List<HechoDTO> obtenerHechosDelUsuario(String username) {
      String urlUsuario =  appUsuario + "/query/getID/"+username;
      Long userid = webApiCallerService.getWithoutAuth(urlUsuario, Long.class);
      if (userid == null) {
        throw new RuntimeException("No se encontró el usuario: " + username);
      }
//      String urlAg=agregador + "/public/hechosU/"+userid;
//      HechoDTO[] hechosArray = webApiCallerService.getWithoutAuth(urlAg, HechoDTO[].class);
//      return hechosArray != null ? Arrays.asList(hechosArray) : List.of();

        String urlAg = fuenteDinamica + "/api/contribuyente/hechos/" + userid;
        return webApiCallerService.getList(urlAg, HechoDTO.class);
    }

    public List<String> obtenerCategorias(){
        return webApiCallerService.get(agregador+"/atributos/categorias",List.class);
    }

    public void guardarHecho(HechoForm form,String username) throws IOException {
        HechoDTO dto = new HechoDTO();
        String urlUsuario =  appUsuario + "/query/getID/"+username;
        Long contribuyente = webApiCallerService.getWithoutAuth(urlUsuario, Long.class);
        dto.setContribuyente(contribuyente);
        dto.setTitulo(form.getTitulo());
        dto.setDescripcion(form.getDescripcion());
        dto.setCategoria(form.getCategoria());
        dto.setUbicacion(form.getUbicacion());
        dto.setFechaDelHecho(form.getFechaDelHecho());
        dto.setFuente(form.getFuente());
        dto.setFechaCreacion(LocalDate.now());
        //TODO llamar al agregador para guardar el hecho, ver como hizo gabi con las colecciones en admin
        //webApiCallerService dinamica crearHecho

        MultipartFile archivo = form.getArchivoMultimedia();
        if (archivo != null && !archivo.isEmpty()) {
            // Por ejemplo, lo convertimos en bytes y lo agregamos al DTO
            byte[] archivoBytes = archivo.getBytes();
            dto.setArchivo(archivoBytes); // agregá un campo byte[] en tu DTO si querés enviar el archivo al backend
            dto.setNombreArchivo(archivo.getOriginalFilename());
        }

        Contenido tipo = form.getContenido() != null ? form.getContenido() : Contenido.TEXTO;
        String contenido = URLEncoder.encode(form.getDescripcion(), StandardCharsets.UTF_8);
        String url = fuenteDinamica + "/api/contribuyente?tipo=" + tipo.name() + "&contenido=" + contenido;
        webApiCallerService.post(url, dto, String.class);


    }

    public boolean editarHecho(Long id, HechoDTO hechoEditado) {
        System.out.println(id);
        try {
            String url = fuenteDinamica + "/api/contribuyente/" + id;
            webApiCallerService.put(url, hechoEditado, String.class);
            return true;
        } catch (Exception e) {
            System.out.println("Error editando hecho");
            return false;
        }
    }


    public void enviarSolicitud(Long idHecho, String fundamento) {
        SolicitudEliminacionDTO dto = new SolicitudEliminacionDTO();
        dto.setIdHecho(idHecho);
        dto.setFundamento(fundamento);
        dto.setEstadoSolicitud("PENDIENTE");
        dto.setFechaDeCreacion(LocalDate.now());

        String url = agregador + "/public/solicitudes";
        webApiCallerService.postWithoutAuth(url, dto, Void.class);
    }

    public Long cantContribuyentes(){
        String urlUsuario =  fuenteDinamica + "/api/contribuyente/cantcontribuyentes";
        return webApiCallerService.getWithoutAuth(urlUsuario, Long.class);
    }
}
