package ar.edu.utn.frba.dds.models.impl;

import ar.edu.utn.frba.dds.models.dtos.inputs.SolicitudInputDto;
import ar.edu.utn.frba.dds.models.iAdapterSolicitudInput;
import org.springframework.stereotype.Component;

@Component
public class AdapterSolicitudInput implements iAdapterSolicitudInput {
  @Override
  public SolicitudInputDto adapter(SolicitudEliminacion solicitud) {
    SolicitudInputDto dto = new SolicitudInputDto();
    dto.setId(solicitud.getId());
    dto.setHechoId(solicitud.getHechoId());
    dto.setFundamento(solicitud.getFundamento());
    dto.setEstadoSolicitud(solicitud.getEstadoSolicitud());
    dto.setFechaDeCreacion(solicitud.getFechaDeCreacion());
    return dto;
  }
}
