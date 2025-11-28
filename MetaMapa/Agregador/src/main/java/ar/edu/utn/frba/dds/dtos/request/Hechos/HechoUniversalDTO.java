package ar.edu.utn.frba.dds.dtos.request.Hechos;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class HechoUniversalDTO {
  private String titulo;
  private String descripcion;
  private String categoria;
  private String ubicacion;
  private Double latitud;
  private Double longitud;
  private LocalDate fechaDelHecho;
  private LocalDate fechaCreacion;
  private String imagenUrl;
  private String tipoFuente;

}
