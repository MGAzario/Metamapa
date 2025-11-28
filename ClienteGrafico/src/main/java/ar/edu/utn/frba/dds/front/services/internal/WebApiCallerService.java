package ar.edu.utn.frba.dds.front.services.internal;

import ar.edu.utn.frba.dds.front.Exceptions.NotFoundException;
import ar.edu.utn.frba.dds.front.models.dto.AuthResponseDTO;
import ar.edu.utn.frba.dds.front.models.dto.RefreshTokenDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class WebApiCallerService {

    private final WebClient webClient;
    private final String authServiceUrl;

    public WebApiCallerService(@Value("${auth.service.url}") String authServiceUrl) {
        this.webClient = WebClient.builder().build();
        this.authServiceUrl = authServiceUrl;
    }

    /**
     * Ejecuta una llamada al API con manejo automático de refresh token
     * @param apiCall función que ejecuta la llamada al API
     * @return resultado de la llamada al API
     */
    public <T> T executeWithTokenRetry(ApiCall<T> apiCall) {
        String accessToken = getAccessTokenFromSession();
        String refreshToken = getRefreshTokenFromSession();
        System.out.printf("accessToken: %s\nrefreshToken: %s\n", accessToken, refreshToken);

        if (accessToken == null) {
            throw new RuntimeException("No hay token de acceso disponible");
        }

        try {
            // Primer intento con el token actual
            return apiCall.execute(accessToken);
        } catch (WebClientResponseException e) {
            if ((e.getStatusCode() == HttpStatus.UNAUTHORIZED || e.getStatusCode() == HttpStatus.FORBIDDEN) && refreshToken != null) {
                try {
                    // Token expirado, intentar refresh
                    AuthResponseDTO newTokens = refreshToken(refreshToken);

                    // Segundo intento con el nuevo token
                    System.out.println("Nuevo accessToken: " + newTokens.getAccessToken());
                    return apiCall.execute(newTokens.getAccessToken());
                } catch (Exception refreshError) {
                    throw new RuntimeException("Error al refrescar token y reintentar: " + refreshError.getMessage(), refreshError);
                }
            }
            if(e.getStatusCode() == HttpStatus.NOT_FOUND){
                throw new NotFoundException(e.getMessage());
            }
            throw new RuntimeException("Error en llamada al API: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error de conexión con el servicio: " + e.getMessage(), e);
        }
    }

    /**
     * Ejecuta una llamada HTTP GET
     */
    public <T> T get(String url, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .get()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }
    public <T> T getSinAutorizacion(String url, Class<T> responseType) {
        return webClient
                .get()
                .uri(url)
                .retrieve()
                .bodyToMono(responseType)
                .block();
    }
    /**
     * Ejecuta una llamada HTTP GET que retorna una lista
     */
    public <T> java.util.List<T> getList(String url, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .get()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .retrieve()
                        .bodyToFlux(responseType)
                        .collectList()
                        .block()
        );
    }

    public <T> java.util.List<T> getListWithoutAuth(String url, Class<T> responseType) {
        return webClient
            .get()
            .uri(url)
            .retrieve()
            .bodyToFlux(responseType)
            .collectList()
            .block();
    }

    /**
     * Ejecuta una llamada HTTP GET con un token específico (sin usar sesión)
     */
    public <T> T getWithAuth(String url, String accessToken, Class<T> responseType) {
        try {
            return webClient
                    .get()
                    .uri(url)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(responseType)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Error en llamada al API: " + e.getMessage(), e);
        }
    }

    public <T> T getWithoutAuth(String url, Class<T> responseType) {
        try {
            return webClient
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(responseType)
                    .block();
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Error en llamada al API: " + e.getStatusCode() + " from GET " + url, e);
        } catch (Exception e) {
            throw new RuntimeException("Error inesperado en llamada al API: " + url, e);
        }
    }


    /**
     * Ejecuta una llamada HTTP POST
     */
    public <T> T postWithoutAuth(String url, Object body, Class<T> responseType) {
        try {
            return webClient
                    .post()
                    .uri(url)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(responseType)
                    .block();
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Error en llamada al API: " + e.getStatusCode() + " from POST " + url, e);
        } catch (Exception e) {
            throw new RuntimeException("Error inesperado en llamada al API: " + url, e);
        }
    }


    public <T> T post(String url, Object body, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .post()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }
    public String postCSV(String url, MultiValueMap<String, Object> body) {
        return executeWithTokenRetry(accessToken ->
                webClient.post()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .body(BodyInserters.fromMultipartData(body))
                        .retrieve()
                        .bodyToMono(String.class) // <--- recibir como String
                        .block()
        );
    }

    /**
     * Ejecuta una llamada HTTP PUT
     */
    public <T> T put(String url, Object body, Class<T> responseType) {
        return executeWithTokenRetry(accessToken ->
                webClient
                        .put()
                        .uri(url)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)  // ===========>>>>> ESTO LO AGREGUE PARA QUE PUEDE ACEPTAR CONSUGERENCIA EL ADMIN
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(responseType)
                        .block()
        );
    }

    public void putVoid(String url, Object body) {
        executeWithTokenRetry(accessToken ->
            webClient.put()
                .uri(url)
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                //.bodyValue(body)
                    .body(body != null ? BodyInserters.fromValue(body) : BodyInserters.empty())
                .retrieve()
                .toBodilessEntity()   // <-- NO ESPERA BODY
                .block()
        );
    }


    /**
     * Ejecuta una llamada HTTP DELETE
     */
    public void delete(String url) {
        executeWithTokenRetry(accessToken -> {
            webClient
                    .delete()
                    .uri(url)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            return null;
        });
    }

    /**
     * Refresca el access token usando el refresh token
     */
    private AuthResponseDTO refreshToken(String refreshToken) {
        try {
            RefreshTokenDTO refreshRequest = RefreshTokenDTO.builder()
                    .refreshToken(refreshToken)
                    .build();

            AuthResponseDTO response = webClient
                    .post()
                    .uri(authServiceUrl + "/auth/refresh")
                    .bodyValue(refreshRequest)
                    .retrieve()
                    .bodyToMono(AuthResponseDTO.class)
                    .block();

            // Actualizar tokens en sesión
            updateTokensInSession(response.getAccessToken(), response.getRefreshToken());
            return response;
        } catch (Exception e) {
            throw new RuntimeException("Error al refrescar token: " + e.getMessage(), e);
        }
    }

    /**
     * Obtiene el access token de la sesión
     */
    private String getAccessTokenFromSession() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = attributes.getRequest();
        return (String) request.getSession().getAttribute("accessToken");
    }

    /**
     * Obtiene el refresh token de la sesión
     */
    private String getRefreshTokenFromSession() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = attributes.getRequest();
        return (String) request.getSession().getAttribute("refreshToken");
    }

    /**
     * Actualiza los tokens en la sesión
     */
    private void updateTokensInSession(String accessToken, String refreshToken) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        request.getSession().setAttribute("accessToken", accessToken);
        request.getSession().setAttribute("refreshToken", refreshToken);
    }

    /**
     * Interfaz funcional para ejecutar llamadas al API con token
     */
    @FunctionalInterface
    public interface ApiCall<T> {
        T execute(String accessToken) throws Exception;
    }
    public String postCSVWithExplicitToken(String url, MultiValueMap<String, Object> body, String accessToken) {
        try {
            return webClient.post()
                    .uri(url)
                    .header("Authorization", "Bearer " + accessToken)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(BodyInserters.fromMultipartData(body))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Error en postCSV asíncrono: " + e.getMessage(), e);
        }
    }

}
