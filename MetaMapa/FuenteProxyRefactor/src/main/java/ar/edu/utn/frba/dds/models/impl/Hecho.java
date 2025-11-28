package ar.edu.utn.frba.dds.models.impl;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
public class Hecho {
  private Long id;
  private String titulo;
  private String descripcion;
  private Set<Categoria> categorias;
  private Double latitud;
  private Double longitud;
  private LocalDate fechaDelHecho;
  private LocalDateTime fechaCreacion;

  public String getUbicacion() {
    return latitud + "," + longitud;
  }
}
