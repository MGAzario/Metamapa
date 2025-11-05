package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.dtos.request.SolicitudEliminacionDTO;

import java.util.List;

public interface ISolicitudEliminacionService {
    void aprobar(Long id);
    void rechazar(Long id);
    Long crearSolicitud(SolicitudEliminacionDTO dto);
    List<SolicitudEliminacionDTO> obtenerPendientes();
    SolicitudEliminacionDTO obtenerPorId(Long id);
}
