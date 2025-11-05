package ar.edu.utn.frba.dds.front.models.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class HechoFiltro {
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