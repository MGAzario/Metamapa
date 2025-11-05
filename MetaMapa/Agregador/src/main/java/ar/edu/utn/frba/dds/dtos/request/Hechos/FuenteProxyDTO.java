package ar.edu.utn.frba.dds.dtos.request.Hechos;

import lombok.Data;

import java.util.List;

@Data
public class FuenteProxyDTO {
    String nombre;
    List<HechoProxyDTO> hechos;
}
