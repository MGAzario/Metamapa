package ar.edu.utn.frba.dds.models.entities.coleccionesYHechos;
import lombok.Data;

@Data
public class SolicitudEliminacion {
    private Hecho hecho;
    private EstadoSolicitud estadoSolicitud;

}
