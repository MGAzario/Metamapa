package ar.edu.utn.frba.dds.models.repositories;


import ar.edu.utn.frba.dds.models.entity.EstadoSolicitud;
import ar.edu.utn.frba.dds.models.entity.SolicitudEliminacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IGestionSolicitudesRepository extends JpaRepository<SolicitudEliminacion, Long> {
    List<SolicitudEliminacion> findByEstadoSolicitud(EstadoSolicitud estado);
}
