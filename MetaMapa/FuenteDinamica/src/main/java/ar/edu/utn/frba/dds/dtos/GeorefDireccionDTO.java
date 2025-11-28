package ar.edu.utn.frba.dds.dtos;

import lombok.Data;

@Data
public class GeorefDireccionDTO {
    private String calle;
    private Integer altura;
    private String direccion;
    private String localidad;
    private String provincia;
    private Double lat;
    private Double lon;
    private String raw;
}