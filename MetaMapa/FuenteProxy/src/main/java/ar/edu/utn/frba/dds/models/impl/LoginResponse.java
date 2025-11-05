package ar.edu.utn.frba.dds.models.impl;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponse {
    private String token;

    public String getToken(){
        return this.token;
    }
}
