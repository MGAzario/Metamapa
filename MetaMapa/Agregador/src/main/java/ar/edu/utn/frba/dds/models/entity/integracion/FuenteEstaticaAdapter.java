package ar.edu.utn.frba.dds.models.entity.integracion;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoUniversalDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
public class FuenteEstaticaAdapter implements IFuenteDatos {
    private final RestTemplate restTemplate;

    @Value("${api.fuentes.estatica.url}")
    private String url;

    public FuenteEstaticaAdapter(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public List<HechoUniversalDTO> obtenerDatos() {
        try {
            HechoUniversalDTO[] respuesta = restTemplate.getForObject(url+"/hechos", HechoUniversalDTO[].class);
            return Arrays.asList(respuesta);
        } catch (Exception e) {
            log.error("Error en Estatica Adapter: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<String> getFuentesDisponibles() {
        return List.of("Fuente Estatica");
    }
}
