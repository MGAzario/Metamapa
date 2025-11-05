package ar.edu.utn.frba.dds.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Data
@Getter @Setter
public class PaginacionRequest {
    private int page;
    private int pageSize;
    private String handle;
    private String modoNavegacion;
    @JsonFormat(pattern = "yyyy-MM-dd") private LocalDate desde;
    @JsonFormat(pattern = "yyyy-MM-dd") private LocalDate hasta;

    private Long catId;
    private String catNombre;
    private Long fuenteId;
    private String fuenteNombre;
    private String ubicTxt;
    private Double lat;
    private Double lon;
    private Double radioKm;
}
