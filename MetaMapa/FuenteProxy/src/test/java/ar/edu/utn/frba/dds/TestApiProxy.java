/*package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.services.impl.ProxyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import static org.mockito.Mockito.mock;

public class TestApiProxy {
    @Test
    @DisplayName("Prueba TestApi")
    public void testApiProxy() {
        WebClient.Builder builder = WebClient.builder();
        ObjectMapper objectMapper = new ObjectMapper();

        ProxyService proxy = new ProxyService(builder, objectMapper);

        proxy.login(System.getenv("API_CATEDRA_USER"), System.getenv("API_CATEDRA_PASSWORD"))
                .doOnError(error -> System.out.println("Error en login: " + error.getMessage()))
                .then(proxy.getHechosCatedra()
                        .doOnError(error -> System.out.println("Error al obtener desastres: " + error.getMessage()))
                        .doOnSuccess(json -> {
                            System.out.println("Respuesta de /api/desastres:");
                            System.out.println(json);
                        })
                )
                .block();
    }

}*/
