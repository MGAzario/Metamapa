package ar.edu.utn.frba.dds.models.impl;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class Usuario {
    private Long id;
    private String usuario;
    private String contrasenia;
    private Rol rol;
    private List<Coleccion> coleccion;
    private List<Coleccion> colecciones;

}
