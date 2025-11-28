package ar.edu.utn.frba.dds.models.impl;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter

public class Coleccion {
  private Long id;
  private String titulo;
  private String descripcion;
  private Usuario creadoPor;
  private Set<Hecho> hechos;
}
