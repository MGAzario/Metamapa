package ar.edu.utn.frba.dds.services.impl;

import ar.edu.utn.frba.dds.services.iLoginService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class LoginService implements iLoginService {

    // TODO: QUIZAS EL MAIL Y LA CONTRASENIA DEBERIAN ESTAR EN UN ARCHIVO DE PROPERTIES IGUAL QUE LA URL DE POSTMAN
    private final WebClient webClient;
    private String token;
    @Autowired
    private TokenProvider tokenProvider;

    @Autowired
    public LoginService(WebClient.Builder builder) {
        this.webClient = builder.baseUrl("http://localhost:8087").build();
    }

    @Override
    public Mono<Void> login(String email, String password) {
        Map<String, String> loginRequest = Map.of(
                "\"email\"", email,
                "\"password\"", password);

        return webClient.post()
                .uri("/public/api/login")
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .bodyValue(loginRequest)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .doOnNext(json -> tokenProvider.setToken(
                        json.path("data").path("access_token").asText()
                ))
                .then();
    }
}
