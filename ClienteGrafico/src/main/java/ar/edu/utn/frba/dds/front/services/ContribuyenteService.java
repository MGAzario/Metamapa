package ar.edu.utn.frba.dds.front.services;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.front.models.dto.*;
import ar.edu.utn.frba.dds.front.services.internal.WebApiCallerService;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.StringUtils;
import java.nio.file.*;

@Slf4j
@Service
public class ContribuyenteService {
    private final WebApiCallerService webApiCallerService;
    private final String agregador;
    private final String fuenteDinamica;
    private final String appUsuario;

    @Value("${app.base.url:estadistica-front.up.railway.app:8080}")
    private String appBaseUrl;
    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    public ContribuyenteService(WebApiCallerService webApiCallerService,
                                @Value("${dinamica}") String fuenteDinamica,
                                @Value("${agregador}") String agregador,
                                @Value("${auth.service.url}") String appUsuario)  {
        this.webApiCallerService = webApiCallerService;
        this.fuenteDinamica = fuenteDinamica;
        this.agregador = agregador;
        this.appUsuario = appUsuario;
    }

    public List<FuenteDTO> obtenerFuentes() {
        return webApiCallerService.getListWithoutAuth(agregador+"/atributos/fuentes", FuenteDTO.class);
    }

    public List<HechoDTO> obtenerHechosDelUsuario(String username) {
      String urlUsuario =  appUsuario + "/query/getID/"+username;
      Long userid = webApiCallerService.getWithoutAuth(urlUsuario, Long.class);
      if (userid == null) {
        throw new RuntimeException("No se encontró el usuario: " + username);
      }
        String urlAg = fuenteDinamica + "/api/contribuyente/hechos/" + userid;
        return webApiCallerService.getList(urlAg, HechoDTO.class);
    }

    public List<String> obtenerCategorias(){
        return webApiCallerService.getSinAutorizacion(agregador+"/atributos/categorias",List.class);
    }
    public void guardarHecho(HechoForm form, String username) throws IOException {
        String urlUsuario = "";
        Long contribuyente = null;
        log.debug("{}", username);
        if (!Objects.equals(username, "anonymousUser")) {
          urlUsuario =  appUsuario + "/query/getID/"+username;
          contribuyente = webApiCallerService.getWithoutAuth(urlUsuario, Long.class);
        }

        MultipartFile archivo = form.getArchivoMultimedia();
        String imagenUrl = null;
        if (archivo != null && !archivo.isEmpty()) {
   String original = StringUtils.cleanPath(archivo.getOriginalFilename());
            String ext = "";
            int i = original.lastIndexOf('.');
            if (i >= 0) ext = original.substring(i);
            String filename = java.util.UUID.randomUUID().toString() + ext;
            Path targetFolder = Paths.get("uploads").toAbsolutePath().normalize();
            Files.createDirectories(targetFolder);
            Path dest = targetFolder.resolve(filename);
            try (InputStream is = archivo.getInputStream()) {
                Files.copy(is, dest, StandardCopyOption.REPLACE_EXISTING);
            }

            imagenUrl = appBaseUrl + "/uploads/" + filename;
        }

        HechoDTO dto = new HechoDTO();
        dto.setContribuyente(contribuyente);
        dto.setTitulo(form.getTitulo());
        dto.setDescripcion(form.getDescripcion());
        dto.setCategoria(form.getCategoria());
        dto.setUbicacion(form.getUbicacion());
        dto.setFechaDelHecho(form.getFechaDelHecho());
        dto.setFuente(form.getFuente());
        dto.setFechaCreacion(LocalDate.now());
        dto.setImagenUrl(imagenUrl);
        if (archivo != null && !archivo.isEmpty()) {
            dto.setNombreArchivo(archivo.getOriginalFilename());
        }
        if (form.getLatitud() != null && form.getLongitud() != null) {
            dto.setLatitud(form.getLatitud());
            dto.setLongitud(form.getLongitud());
            if (form.getDireccion() != null && !form.getDireccion().isBlank()) {
                dto.setUbicacion(form.getDireccion());
            }}

        Contenido tipo = form.getContenido() != null ? form.getContenido() : Contenido.TEXTO;
        String contenido = URLEncoder.encode(form.getDescripcion(), StandardCharsets.UTF_8);
        String url = fuenteDinamica + "/api/contribuyente?tipo=" + tipo.name() + "&contenido=" + contenido;
        webApiCallerService.postWithoutAuth(url, dto, String.class);
    }

    public boolean editarHecho(Long id, HechoDTO hechoEditado) {
        log.debug("{}", id);
        try {
            String url = fuenteDinamica + "/api/contribuyente/" + id;
            webApiCallerService.put(url, hechoEditado, String.class);
            return true;
        } catch (Exception e) {
            log.error("Error editando hecho");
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

    public List<GeorefDireccionDTO> buscarDireccionesGeoref(String texto, int max) {
        if (texto == null || texto.trim().length() < 1) return List.of();
        String q = URLEncoder.encode(texto.trim(), StandardCharsets.UTF_8);
        String url = fuenteDinamica + "/api/georef/autocomplete?texto=" + q + "&max=" + max;
        try {
            log.debug("[Front->Dinamica] GET " + url + " (sin auth)");
            return webApiCallerService.getListWithoutAuth(url, GeorefDireccionDTO.class);
        } catch (Exception e) {
            log.error("[Front->Dinamica] Error llamando a georef dinamica: " + e.getMessage());
            return List.of();
        }
    }

}
