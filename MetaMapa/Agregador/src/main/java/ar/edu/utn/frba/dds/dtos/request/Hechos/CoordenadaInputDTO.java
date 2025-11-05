package ar.edu.utn.frba.dds.dtos.request.Hechos;

import lombok.Data;

@Data
public class CoordenadaInputDTO {
    private Long id;
    private double latitud;
    private double longitud;
}
