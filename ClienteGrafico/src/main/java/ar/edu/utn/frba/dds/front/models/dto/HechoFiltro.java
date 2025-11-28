package ar.edu.utn.frba.dds.front.models.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class HechoFiltro {
    private LocalDate desde;
    private LocalDate hasta;
    private String categoria; // Cambiado de Long catId a String
    private Long fuenteId;    // Asumiendo que fuentes siguen siendo objetos con ID
    private Double lat;
    private Double lon;
    private Double radioKm;
    private String ubicTxt;

}