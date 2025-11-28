package ar.edu.utn.frba.dds.front.models.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@NoArgsConstructor
public class HechosFiltroDTO {
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate desde;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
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
