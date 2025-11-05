package ar.edu.utn.frba.dds.models.entity.Mappers;

import ar.edu.utn.frba.dds.dtos.request.SolicitudEliminacionDTO;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.entity.SolicitudEliminacion;

public class SolicitudEliminacionMapper {
    public static SolicitudEliminacion fromDTO(SolicitudEliminacionDTO dto, Hecho hecho) {
        return new SolicitudEliminacion(hecho, dto.getFundamento());
    }
}
