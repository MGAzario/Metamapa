package ar.edu.utn.frba.dds.front.models.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class PaginacionRequest {
    int page;
    int pageSize;
    String handle;
    String modoNavegacion;
    private LocalDate desde;
    private LocalDate hasta;
    private Long catId;
    private String catNombre;
    private Long fuenteId;
    private String fuenteNombre;
    private String ubicTxt;
    private Double lat;
    private Double lon;
    private Double radioKm;


}
