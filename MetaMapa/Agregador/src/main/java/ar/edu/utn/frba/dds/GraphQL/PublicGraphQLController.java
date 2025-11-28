package ar.edu.utn.frba.dds.graphql;

import ar.edu.utn.frba.dds.dtos.PaginacionRequest;
import ar.edu.utn.frba.dds.dtos.response.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoDTO;
import ar.edu.utn.frba.dds.dtos.response.HechoOutputDTO;
import ar.edu.utn.frba.dds.dtos.response.HechosPageResponse;
import ar.edu.utn.frba.dds.services.IColeccionesService;
import ar.edu.utn.frba.dds.services.IHechosService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.util.List;

@Controller
public class PublicGraphQLController {

    private final IColeccionesService coleccionesService;
    private final IHechosService hechosService;

    public PublicGraphQLController(IColeccionesService coleccionesService,
                                   IHechosService hechosService) {
        this.coleccionesService = coleccionesService;
        this.hechosService = hechosService;
    }

    @QueryMapping
    public HechosPageResponse hechos(@Argument PaginacionHechosInput paginacion) {
        PaginacionRequest request = new PaginacionRequest();

        // page / pageSize (con defaults por si vienen null)
        request.setPage(paginacion.page() != null ? paginacion.page() : 0);
        request.setPageSize(paginacion.pageSize() != null ? paginacion.pageSize() : 20);

        request.setHandle(paginacion.handle());
        request.setModoNavegacion(paginacion.modoNavegacion());

        if (paginacion.desde() != null && !paginacion.desde().isBlank()) {
            request.setDesde(LocalDate.parse(paginacion.desde()));
        }
        if (paginacion.hasta() != null && !paginacion.hasta().isBlank()) {
            request.setHasta(LocalDate.parse(paginacion.hasta()));
        }

        request.setCatId(paginacion.catId());
        request.setCatNombre(paginacion.catNombre());
        request.setFuenteId(paginacion.fuenteId());
        request.setFuenteNombre(paginacion.fuenteNombre());
        request.setUbicTxt(paginacion.ubicTxt());
        request.setLat(paginacion.lat());
        request.setLon(paginacion.lon());
        request.setRadioKm(paginacion.radioKm());

        return coleccionesService.obtenerHechos(request);
    }

    @QueryMapping
    public List<HechoOutputDTO> hechosDeUsuario(@Argument Long usuarioId) {
        return hechosService.obtenerHechosDeUsuario(usuarioId);
    }

    @QueryMapping
    public List<HechoDTO> hechosRandom(@Argument Integer cantidad) {
        int cantidadReal = (cantidad != null) ? cantidad : 100;
        return coleccionesService.obtenerHechosRandom(cantidadReal);
    }

    @QueryMapping
    public List<ColeccionOutputDTO> coleccionRandom(@Argument Integer cantidad) {
        int cantidadReal = (cantidad != null) ? cantidad : 10;
        return coleccionesService.obtenerColeccionRandom(cantidadReal);
    }

    @QueryMapping
    public Long cantHechos() {
        return hechosService.obtenerCantHechos();
    }

    @QueryMapping
    public Long cantColecciones() {
        return coleccionesService.obtenerCantColecciones();
    }
}