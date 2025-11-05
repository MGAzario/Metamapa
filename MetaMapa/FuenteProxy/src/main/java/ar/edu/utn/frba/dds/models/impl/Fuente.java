package ar.edu.utn.frba.dds.models.impl;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter
@Setter
public class Fuente {
    private String nombre;
    private List<Hecho> hechos;
}