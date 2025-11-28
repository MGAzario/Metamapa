package ar.edu.utn.frba.dds.dtos.outputs;

import java.time.LocalDate;
import lombok.Data;

@Data
public class HechoOutputDto {
  private Long id;
  private String titulo;
  private String descripcion;
  private String categoria;
  private String ubicacion;
  private CoordenadaOutputDto coordenada;
  private LocalDate fechaDelHecho;
  private LocalDate fechaCreacion;
  private Boolean esAnonimo;
  private String estadoRevision;
  private String tipoContenido;
  private String imagenUrl;
  private SugerenciaResponse sugerencia;
}
