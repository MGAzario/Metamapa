package ar.edu.utn.frba.dds.models.dtos.outputs;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Data
@Getter
@Setter
public class HechoOutputDto {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private LocalDate fechaDelHecho;
    private LocalDate fechaCreacion;
    private String tipoFuente;
  }

