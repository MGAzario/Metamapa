package ar.edu.utn.frba.dds.models.impl;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class Categoria {
    private Long id;
    private String nombre;
    private Set<Hecho> hechos;
}
