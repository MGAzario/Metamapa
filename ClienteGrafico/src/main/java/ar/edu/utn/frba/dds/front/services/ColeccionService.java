package ar.edu.utn.frba.dds.front.services;

import ar.edu.utn.frba.dds.front.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.front.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ColeccionService {

    private final WebApiCallerService webApiCallerService;
    private final String agregador;
    private final MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter;

    public ColeccionService(WebApiCallerService webApiCallerService,
                            @Value("${agregador}") String agregador, MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter) {
        this.webApiCallerService = webApiCallerService;
        this.agregador = agregador;
        this.mappingJackson2HttpMessageConverter = mappingJackson2HttpMessageConverter;
    }

    public Page<ColeccionDTO> listarColecciones(int page, int pageSize) {
        List<Integer> pagina = List.of(page, pageSize);
        List<ColeccionDTO> colecciones = webApiCallerService.postWithoutAuth(
                agregador + "/public/listar_colecciones",
                pagina,
                List.class
        );


        Pageable pageable = PageRequest.of(page, pageSize);
        return new PageImpl<>(colecciones, pageable, colecciones.size());
    }

    public List<ColeccionDTO> obtenerColeccionesRandom(){
        return webApiCallerService.getListWithoutAuth(agregador+"/public/coleccionRandom", ColeccionDTO.class);
    }

    public Long obtenerCantColecciones(){
        return webApiCallerService.getWithoutAuth(agregador+"/public/cantColecciones", Long.class);
    }
}
