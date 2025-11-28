package ar.edu.utn.frba.dds.services.impl;
import ar.edu.utn.frba.dds.models.dtos.inputs.SolicitudInputDto;
import ar.edu.utn.frba.dds.models.impl.*;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;
import java.time.LocalDate;
import java.util.stream.Collectors;

@Service
public class FuenteMetaMapaService {
    private final List<Hecho> hechos = new ArrayList<>();
    private final List<Coleccion> colecciones = new ArrayList<>();
    private final List<SolicitudEliminacion> solicitudes = new ArrayList<>();
    private final Fuente fuente = new Fuente();

    public FuenteMetaMapaService() {
        this.fuente.setNombre("MetaMapa");
    }


    public List<Hecho> getAllHechosFiltrados(Categoria categoria,
                                             LocalDate fechaReporteDesde,
                                             LocalDate fechaReporteHasta,
                                             LocalDate fechaAcontecimientoDesde,
                                             LocalDate fechaAcontecimientoHasta,
                                             String ubicacion) {

        List<Hecho> hechosFiltrados = hechos.stream()
                .filter(h -> categoria == null || h.getCategorias().contains(categoria))
                .filter(h -> fechaReporteDesde == null || !h.getFechaCreacion().isBefore(fechaReporteDesde.atStartOfDay()))
                .filter(h -> fechaReporteHasta == null || !h.getFechaCreacion().isAfter(fechaReporteHasta.atStartOfDay()))
                .filter(h -> fechaAcontecimientoDesde == null || !h.getFechaDelHecho().isBefore(fechaAcontecimientoDesde))
                .filter(h -> fechaAcontecimientoHasta == null || !h.getFechaDelHecho().isAfter(fechaAcontecimientoHasta))
                .filter(hecho -> ubicacion == null || ubicacion.equalsIgnoreCase(hecho.getUbicacion()))
                .collect(Collectors.toList());
        fuente.getHechos().addAll(hechos);

        return hechosFiltrados;
    }

    public List<Coleccion> getAllColecciones() {
        return colecciones;
    }

    public List<Hecho> getHechosDeColeccionFiltrados(Long id,
                                                     Categoria categoria,
                                                     LocalDate fechaReporteDesde,
                                                     LocalDate fechaReporteHasta,
                                                     LocalDate fechaAcontecimientoDesde,
                                                     LocalDate fechaAcontecimientoHasta,
                                                     String ubicacion) {

        List<Hecho> hechosFiltrados = colecciones.stream()
                .filter(c -> Objects.equals(c.getId(), id))
                .findFirst()
                .map(c -> c.getHechos().stream()
                        .filter(h -> categoria == null || h.getCategorias().contains(categoria))
                        .filter(h -> fechaReporteDesde == null || !h.getFechaCreacion().isBefore(fechaReporteDesde.atStartOfDay()))
                        .filter(h -> fechaReporteHasta == null || !h.getFechaCreacion().isAfter(fechaReporteHasta.atStartOfDay()))
                        .filter(h -> fechaAcontecimientoDesde == null || !h.getFechaDelHecho().isBefore(fechaAcontecimientoDesde))
                        .filter(h -> fechaAcontecimientoHasta == null || !h.getFechaDelHecho().isAfter(fechaAcontecimientoHasta))
                        .filter(hecho -> ubicacion == null || ubicacion.equalsIgnoreCase(hecho.getUbicacion()))
                        .collect(Collectors.toList()))
                .orElse(List.of());

        fuente.getHechos().addAll(hechos);

        return hechosFiltrados;
    }

    public SolicitudEliminacion crearSolicitudEliminacion(SolicitudInputDto dto) {
        SolicitudEliminacion solicitud = new SolicitudEliminacion();
        solicitud.setId(dto.getId());
        solicitud.setHechoId(dto.getHechoId());
        solicitud.setFundamento(dto.getFundamento());
        solicitud.setEstadoSolicitud(EstadoSolicitud.PENDIENTE);
        solicitud.setFechaDeCreacion(LocalDateTime.now());
        solicitudes.add(solicitud);
        return solicitud;
    }

}
