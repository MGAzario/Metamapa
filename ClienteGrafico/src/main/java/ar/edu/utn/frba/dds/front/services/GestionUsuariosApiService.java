package ar.edu.utn.frba.dds.front.services;

import ar.edu.utn.frba.dds.front.Exceptions.NotFoundException;
import ar.edu.utn.frba.dds.front.models.dto.AuthResponseDTO;
import ar.edu.utn.frba.dds.front.models.dto.Rol;
import ar.edu.utn.frba.dds.front.models.dto.UsuarioDTO;
import ar.edu.utn.frba.dds.front.services.internal.WebApiCallerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

@Service
public class GestionUsuariosApiService {
    private static final Logger log = LoggerFactory.getLogger(GestionUsuariosApiService.class);
    private final WebClient webClient;
    private final WebApiCallerService webApiCallerService;
    private final String authServiceUrl;
    private final String usuarioServiceUrl;

    @Autowired
    public GestionUsuariosApiService(
            WebApiCallerService webApiCallerService,
            @Value("${auth.service.url}") String authServiceUrl,
            @Value("${usuario.service.url}") String alumnosServiceUrl) {
        this.webClient = WebClient.builder().build();
        this.webApiCallerService = webApiCallerService;
        this.authServiceUrl = authServiceUrl;
        this.usuarioServiceUrl = alumnosServiceUrl;
    }

    public UsuarioDTO crearUsuario(UsuarioDTO usuarioDTO) {
        UsuarioDTO response = webApiCallerService.postWithoutAuth(
                usuarioServiceUrl + "/usuario/crear",
                usuarioDTO,
                UsuarioDTO.class
        );
        if (response == null) {
            throw new RuntimeException("Error al crear usuario en el servicio externo");
        }
        return response;
    }


    public UsuarioDTO obtenerUsuarioPorNombreUsuario(String usuario) {
        UsuarioDTO response = webApiCallerService.getWithoutAuth(
                usuarioServiceUrl + "/usuario/check/" + usuario,
                UsuarioDTO.class
        );
        if (response == null) {
            throw new NotFoundException("Alumno", usuario);
        }
        return response;
    }

    public AuthResponseDTO login(String username, String password) {
        try {
            System.out.println("username: " + username);
            AuthResponseDTO response = webClient
                    .post()
                    .uri(authServiceUrl + "/auth")
                    .bodyValue(Map.of(
                            "username", username,
                            "password", password
                    ))
                    .retrieve()
                    .bodyToMono(AuthResponseDTO.class)
                    .block();
            return response;
        } catch (WebClientResponseException e) {
            log.error(e.getMessage());
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                // Login fallido - credenciales incorrectas
                return null;
            }
            // Otros errores HTTP
            throw new RuntimeException("Error en el servicio de autenticación: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error de conexión con el servicio de autenticación: " + e.getMessage(), e);
        }
    }

    public Rol getRol(String username) {
        System.out.println("username que le mando al post: " + username);
        try {
            Rol response = webApiCallerService.post(
                    authServiceUrl + "/auth/user/roles-permisos", username,
                    Rol.class
            );
            return response;
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException("Error al obtener roles y permisos: " + e.getMessage(), e);
        }
    }

    public boolean existeUsuario(String nombreUsuario) {
        try {
            obtenerUsuarioPorNombreUsuario(nombreUsuario);
            return true;
        } catch (NotFoundException e) {
            return false;
        } catch (Exception e) {
            throw new RuntimeException("Error al verificar existencia del usuario: " + e.getMessage(), e);
        }
    }



}
