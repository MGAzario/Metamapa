package ar.edu.utn.frba.dds.models.dtos.outputs;
import ar.edu.utn.frba.dds.models.impl.Hecho;
import ar.edu.utn.frba.dds.models.impl.Usuario;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Data
@Getter
@Setter

public class ColeccionOutputDto {
  private long id;
  private String titulo;
  private String descripcion;
  private Usuario creadoPor;
  private Set<Hecho> hechos;
}
