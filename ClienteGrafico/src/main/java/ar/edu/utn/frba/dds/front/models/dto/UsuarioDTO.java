package ar.edu.utn.frba.dds.front.models.dto;

import lombok.Data;

@Data
public class UsuarioDTO {
    String usuario;
    String contrasenia;
    String nombre;
    String mail;
    String telefono;
}
