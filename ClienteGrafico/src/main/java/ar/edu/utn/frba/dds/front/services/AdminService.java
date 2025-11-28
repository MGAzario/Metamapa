package ar.edu.utn.frba.dds.front.services;

import ar.edu.utn.frba.dds.front.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.front.models.dto.ColeccionForm;
import ar.edu.utn.frba.dds.front.models.dto.FuenteDTO;
import ar.edu.utn.frba.dds.front.models.dto.SolicitudEliminacionDTO;
import ar.edu.utn.frba.dds.front.models.dto.SugerenciaRequest;
import ar.edu.utn.frba.dds.front.services.internal.WebApiCallerService;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.config.Task;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class AdminService {
    private static final Logger log = LoggerFactory.getLogger(GestionUsuariosApiService.class);
    private final WebApiCallerService webApiCallerService;
    private final String fuenteEstatica;
    private final String agregador;
    private final String dinamica;
    private TaskStatusManager taskStatusManager;

    @Autowired
    public AdminService(WebApiCallerService webApiCallerService,
                        @Value("${estatica}") String estatica,
                        @Value("${agregador}") String agregador,
                        @Value("${dinamica}") String dinamica,
                        TaskStatusManager taskStatusManager) {
        this.webApiCallerService = webApiCallerService;
        this.fuenteEstatica = estatica;
        this.agregador = agregador;
        this.dinamica = dinamica;
        this.taskStatusManager = taskStatusManager;
    }


    @Async // Se ejecuta en otro hilo
    public void importarAsync(String taskId, byte[] bytesArchivo, String nombreOriginal, String accessToken) {
        try {
            taskStatusManager.iniciar(taskId);

            // 1. Reconstruir el body con el archivo
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new ByteArrayResource(bytesArchivo) {
                @Override
                public String getFilename() {
                    return nombreOriginal;
                }
            });

            // 2. Llamada al Backend USANDO EL TOKEN EXPLÍCITO
            // Usamos el método nuevo que no busca en sesión
            String response = webApiCallerService.postCSVWithExplicitToken(
                    fuenteEstatica + "/estatica/importar",
                    body,
                    accessToken
            );

            System.out.println("Respuesta Backend: " + response);
            taskStatusManager.finalizar(taskId);

        } catch (Exception e) {
            System.err.println("Error async: " + e.getMessage());
            taskStatusManager.error(taskId, "Error al importar: " + e.getMessage());
        }
    }

    public void actualizarFuentes(){
        webApiCallerService.get(agregador+"/fuentes/actualizar", void.class);
    }

    public void crearColeccion(ColeccionForm form){
        webApiCallerService.post(agregador+"/admin/create",form, ColeccionDTO.class);
    }

    public List<String> obtenerCriterios(){
        return webApiCallerService.get(agregador+"/atributos/criterios",List.class);
    }
    public List<String> obtenerCategorias(){
        return webApiCallerService.get(agregador+"/atributos/categorias",List.class);
    }
    public List<String> obtenerUbicaciones(){
        return webApiCallerService.get(agregador+"/atributos/ubicaciones",List.class);
    }
    public List<ColeccionDTO> obtenerColecciones(){
        List<ColeccionDTO> lista = webApiCallerService.getList(
            agregador+"/atributos/colecciones",ColeccionDTO.class);
        lista.forEach(c -> System.out.println("DTO del back: " + c));
        return lista;
    }

    public List<FuenteDTO> obtenerFuentes(){
        List<FuenteDTO> fuentes = webApiCallerService.getList(agregador+"/atributos/fuentes", FuenteDTO.class);
        for(FuenteDTO fuente : fuentes){
            String nombre = fuente.getNombre();
            if (nombre != null) {
              fuente.setNombre(StringUtils.capitalize(nombre.toLowerCase()));
            }
            System.out.println(fuente.getNombre());
        }
        return fuentes;
    }

    public void eliminarColeccion(String handle){
        System.out.println("Handle: " + handle);
        webApiCallerService.delete(agregador+"/admin/delete/"+handle);
    }

    public void editarColeccion(ColeccionForm form){
        ColeccionDTO dto = new ColeccionDTO();
        dto.setTitulo(form.getTitulo());
        dto.setDescripcion(form.getDescripcion());
        dto.setFuentes(form.getFuentes());
        dto.setCriterioSeleccionados(form.getCriteriosSeleccionados());
        dto.setAlgoritmoConsenso(form.getAlgoritmoConsenso());
        dto.setHandle(form.getHandle());
        webApiCallerService.put(agregador+"/admin/update", dto, ColeccionDTO.class);
    }

    //solicitudes
    public List<SolicitudEliminacionDTO> obtenerSolicitudes() {
        return webApiCallerService.getList(agregador + "/admin/solicitudes/pendientes", SolicitudEliminacionDTO.class);
    }

    public SolicitudEliminacionDTO obtenerSolicitudPorId(Long id) {
        return webApiCallerService.get(agregador + "/admin/gestionarSolicitudes/" + id, SolicitudEliminacionDTO.class);
    }

    public boolean procesarSolicitud(Long id, String accion) {
        String url = agregador + "/admin/solicitudes/" + id + "/procesar?accion=" + accion;
        Map<String,String> body = new HashMap<>();
        body.put("accion", accion); // aunque el backend no lo use, webClient necesita un body no nulo
        try {
            webApiCallerService.put(url, body, Void.class);
            return true;
        } catch (Exception e) {
            log.error("Error procesando solicitud {} con acción {}: {}", id, accion, e.getMessage());
            return false;
        }
    }

    public void aceptarConSugerencia(Long id, String texto) {

        SugerenciaRequest request = new SugerenciaRequest();
        request.setTexto(texto);

        System.out.println("➡ Enviando sugerencia al servicio externo: " + texto);

        webApiCallerService.putVoid(
            dinamica + "/api/administrador/revisar/" + id + "/ACEPTADO_CON_SUGERENCIA",
            request
        );
    }
}

