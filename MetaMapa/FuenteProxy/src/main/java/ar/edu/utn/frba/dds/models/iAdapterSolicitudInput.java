package ar.edu.utn.frba.dds.models;

import ar.edu.utn.frba.dds.models.dtos.inputs.SolicitudInputDto;
import ar.edu.utn.frba.dds.models.impl.SolicitudEliminacion;

public interface iAdapterSolicitudInput {
  SolicitudInputDto adapter(SolicitudEliminacion solicitud);
}
