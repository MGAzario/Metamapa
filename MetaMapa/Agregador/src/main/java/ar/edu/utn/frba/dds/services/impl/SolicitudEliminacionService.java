package ar.edu.utn.frba.dds.services.impl;


import ar.edu.utn.frba.dds.models.entity.Mappers.SolicitudEliminacionMapper;
import ar.edu.utn.frba.dds.dtos.request.SolicitudEliminacionDTO;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.entity.SolicitudEliminacion;
import ar.edu.utn.frba.dds.models.repositories.IGestionSolicitudesRepository;
import ar.edu.utn.frba.dds.models.repositories.IHechosRepository;
import ar.edu.utn.frba.dds.models.entity.EstadoSolicitud;
import ar.edu.utn.frba.dds.services.ISolicitudEliminacionService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class SolicitudEliminacionService implements ISolicitudEliminacionService {


    private final IGestionSolicitudesRepository solicitudesRepository;
    private final IHechosRepository hechosRepository;

    @Override
    @Transactional
    public void aprobar(Long id) {
        SolicitudEliminacion solicitud = solicitudesRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Solicitud de eliminación no encontrada con id: " + id));
        if (solicitud.getEstadoSolicitud() != EstadoSolicitud.PENDIENTE) {
            throw new IllegalStateException("La solicitud ya fue " + solicitud.getEstadoSolicitud());
        }
        Hecho h = solicitud.getHecho();
        h.darDeBaja();
        //TODO que las colecciones no tomen el hecho dado de baja
        solicitud.aceptada();
        solicitudesRepository.save(solicitud);
    }

    @Override
    @Transactional
    public void rechazar(Long id) {
        SolicitudEliminacion solicitud = solicitudesRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Solicitud de eliminación no encontrada con id: " + id));
        if (solicitud.getEstadoSolicitud() != EstadoSolicitud.PENDIENTE) {
            throw new IllegalStateException("La solicitud ya fue " + solicitud.getEstadoSolicitud());
        }
        solicitud.rechazada();
        solicitudesRepository.save(solicitud);
    }
    @Override
    @Transactional
    public Long crearSolicitud(SolicitudEliminacionDTO dto) {
        Hecho hecho = hechosRepository.findById(dto.getIdHecho()).orElseThrow(() ->
                new EntityNotFoundException("Hecho no encontrado: " + dto.getIdHecho()));

        SolicitudEliminacion solicitud = SolicitudEliminacionMapper.fromDTO(dto, hecho);

        solicitudesRepository.save(solicitud);
        return solicitud.getId();
    }


    public List<SolicitudEliminacionDTO> obtenerPendientes() {
        List<SolicitudEliminacionDTO> respuesta = new ArrayList<>();

        List<SolicitudEliminacion> solicitudes = solicitudesRepository.findByEstadoSolicitud(EstadoSolicitud.PENDIENTE);
        for(SolicitudEliminacion s : solicitudes){
            SolicitudEliminacionDTO dto = new SolicitudEliminacionDTO();
            dto.setId(s.getId());
            dto.setFundamento(s.getFundamento());
            dto.setIdHecho(s.getHecho().getId());
            dto.setEstadoSolicitud(s.getEstadoSolicitud().toString());
            dto.setFechaDeCreacion(s.getFechaDeCreacion());
            respuesta.add(dto);
        }
        return respuesta;
    }

    public SolicitudEliminacionDTO obtenerPorId(Long id) {
        Optional<SolicitudEliminacion> sol= solicitudesRepository.findById(id);
        SolicitudEliminacionDTO dto = new SolicitudEliminacionDTO();
        if(sol.isPresent()) {
            dto.setId(sol.get().getId());
            dto.setFundamento(sol.get().getFundamento());
            dto.setIdHecho(sol.get().getHecho().getId());
            dto.setEstadoSolicitud(sol.get().getEstadoSolicitud().toString());
            dto.setFechaDeCreacion(sol.get().getFechaDeCreacion());
        }
        return dto;
    }
}
