package ar.edu.utn.frba.dds.front.services;

import ar.edu.utn.frba.dds.front.models.dto.HechoDTO;
import ar.edu.utn.frba.dds.front.models.dto.HechoFiltro;
import ar.edu.utn.frba.dds.front.models.dto.HechosPageResponse;
import ar.edu.utn.frba.dds.front.models.dto.PaginacionRequest;
import ar.edu.utn.frba.dds.front.services.internal.WebApiCallerService;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class HechosService {

    WebApiCallerService webApiCallerService;
    private final String agregador;
    private final String dinamica;

    public HechosService(WebApiCallerService webApiCallerService,
                         @Value("${agregador}") String agregador,
                         @Value("${dinamica}") String dinamica) {
        this.webApiCallerService = webApiCallerService;
        this.agregador = agregador;
        this.dinamica = dinamica;
    }

    public Page<HechoDTO> listarHechos(int page, int pageSize, String handle, String modoNavegacion, HechoFiltro f) {
        PaginacionRequest req = new PaginacionRequest();
        req.setPage(page);
        req.setPageSize(pageSize);
        req.setHandle(handle);
        req.setModoNavegacion(modoNavegacion);

        // filtros
        req.setDesde(f.getDesde());
        req.setHasta(f.getHasta());
        //req.setCatId(f.getCatId());
        req.setCatNombre(f.getCategoria());
        //req.setCatNombre(f.getCatNombre());
        req.setFuenteId(f.getFuenteId());
        //req.setFuenteNombre(f.getFuenteNombre());
        req.setUbicTxt(f.getUbicTxt());
        req.setLat(f.getLat());
        req.setLon(f.getLon());
        req.setRadioKm(f.getRadioKm());

        HechosPageResponse response = webApiCallerService.postWithoutAuth(
                agregador + "/public/hechos",
                req,
                HechosPageResponse.class
        );

        Pageable pageable = PageRequest.of(page, pageSize);
        return new PageImpl<>(response.getContent(), pageable, response.getTotalElements());
    }

    public List<HechoDTO> obtenerHechosRandom() {
        return webApiCallerService.getListWithoutAuth(agregador + "/public/hechosRandom", HechoDTO.class);
    }

    public List<HechoDTO> obtenerHechosPendientes() {
        return webApiCallerService.getList(dinamica + "/api/administrador/pendientes", HechoDTO.class);
    }

    public void gestionarHechos(Long id, String estado) {
        //webApiCallerService.put(dinamica+"/api/administrador/revisar/"+id+"/"+estado, id, String.class);
        webApiCallerService.putVoid(dinamica+"/api/administrador/revisar/"+id+"/"+estado, null);
    }

    public Long obtenerCantidadHechos(){
        return webApiCallerService.getWithoutAuth(agregador + "/public/cantHechos", Long.class);
    }
}
