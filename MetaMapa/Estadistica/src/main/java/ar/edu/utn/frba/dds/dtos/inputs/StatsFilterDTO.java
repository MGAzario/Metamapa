package ar.edu.utn.frba.dds.dtos.inputs;

import lombok.Data;
import org.springframework.stereotype.Component;

@Component
@Data
public class StatsFilterDTO {
    String coleccion;
    String categoria;
    String provincia;
    String categoria2;

}
