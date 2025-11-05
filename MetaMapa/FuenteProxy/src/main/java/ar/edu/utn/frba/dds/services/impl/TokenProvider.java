package ar.edu.utn.frba.dds.services.impl;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
public class TokenProvider {
    private String token;

    public void setToken(String token) {
        this.token = token;
    }

    public String getToken() {
        if (token == null) {
            throw new RuntimeException("Token no seteado. Hacé login primero.");
        }
        return token;
    }
}