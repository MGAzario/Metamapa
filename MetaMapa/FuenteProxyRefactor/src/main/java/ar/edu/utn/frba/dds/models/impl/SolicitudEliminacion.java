package ar.edu.utn.frba.dds.models.impl;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class SolicitudEliminacion {
    private Long id;
    private Long hechoId;
    private String fundamento;
    private EstadoSolicitud estadoSolicitud;
    private LocalDateTime fechaDeCreacion;

    public void aceptada(){
        this.estadoSolicitud = EstadoSolicitud.APROBADA;
    }

    public void rechazada(){
        this.estadoSolicitud = EstadoSolicitud.RECHAZADA;
    }

    public void cambiarEstado(EstadoSolicitud estado){
        this.estadoSolicitud = estado;
    }
}
