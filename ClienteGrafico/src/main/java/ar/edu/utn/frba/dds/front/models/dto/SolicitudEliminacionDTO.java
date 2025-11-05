package ar.edu.utn.frba.dds.front.models.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SolicitudEliminacionDTO {
    private Long id;
    private Long idHecho;
    private String fundamento;
    private String estadoSolicitud;
    private LocalDate fechaDeCreacion;
}

