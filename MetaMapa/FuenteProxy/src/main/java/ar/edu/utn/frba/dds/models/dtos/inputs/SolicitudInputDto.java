package ar.edu.utn.frba.dds.models.dtos.inputs;

import ar.edu.utn.frba.dds.models.impl.EstadoSolicitud;
import ar.edu.utn.frba.dds.models.impl.Hecho;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Data
@Getter
@Setter

public class SolicitudInputDto {
  private Long id;
  private Long hechoId;
  private String fundamento;
  private EstadoSolicitud estadoSolicitud;
  private LocalDateTime fechaDeCreacion;
}
