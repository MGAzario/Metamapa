package ar.edu.utn.frba.dds.models.entities.coleccionesYHechos;

import lombok.*;
import java.util.Set;

@Data
public class Coleccion {
    private String titulo;
    private Set<Hecho> hechos;
}

