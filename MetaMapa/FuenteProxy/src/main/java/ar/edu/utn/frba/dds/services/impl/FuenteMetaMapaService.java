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

    @PostConstruct //PROVISORIO, para probar que funcionen los GET y POST
    private void inicializarDatosDePrueba() {
        Categoria categoriaIncendios = new Categoria();
        categoriaIncendios.setId(1L);
        categoriaIncendios.setNombre("Incendios Forestales");

        Categoria categoriaTsunami = new Categoria();
        categoriaTsunami.setId(2L);
        categoriaTsunami.setNombre("Tsunami");

        Hecho hecho1 = new Hecho();
        hecho1.setId(101L);
        hecho1.setTitulo("Incendio");
        hecho1.setDescripcion("Se incencio una fabrica.");
        hecho1.setLatitud(-34.568);
        hecho1.setLongitud(-58.455);
        hecho1.setFechaDelHecho(LocalDate.of(2025, 9, 1));
        hecho1.setFechaCreacion(LocalDateTime.of(2025, 9, 1, 10, 0));
        hecho1.setCategorias(Set.of(categoriaIncendios));

        Hecho hecho2 = new Hecho();
        hecho2.setId(102L);
        hecho2.setTitulo("Tsunami en Tailandia");
        hecho2.setDescripcion("Terrible accidente.");
        hecho2.setLatitud(-34.588);
        hecho2.setLongitud(-58.412);
        hecho2.setFechaDelHecho(LocalDate.of(2025, 9, 5));
        hecho2.setFechaCreacion(LocalDateTime.of(2025, 9, 5, 14, 30));
        hecho2.setCategorias(Set.of(categoriaTsunami));

        categoriaIncendios.setHechos(Set.of(hecho1));
        categoriaTsunami.setHechos(Set.of(hecho2));

        this.hechos.add(hecho1);
        this.hechos.add(hecho2);

        Coleccion coleccion1 = new Coleccion();
        coleccion1.setId(1L);
        coleccion1.setTitulo("Hechos de Septiembre");
        coleccion1.setHechos(new HashSet<>(List.of(hecho1, hecho2)));
        this.colecciones.add(coleccion1);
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
