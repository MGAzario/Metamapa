package ar.edu.utn.frba.dds.dtos.request.Hechos;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Getter
public class HechoEstaticaDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private LocalDate fechaDelHecho;
    private LocalDate fechaCreacion;
}
