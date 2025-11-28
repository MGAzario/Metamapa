package ar.edu.utn.frba.dds.models.impl;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CatedraLoginResponse {
    private boolean error;
    private String message;
    private LoginData data; // El token está adentro de este objeto

    @Data
    @NoArgsConstructor
    public static class LoginData {
        @JsonProperty("access_token")
        private String accessToken;

        @JsonProperty("token_type")
        private String tokenType;
    }
}