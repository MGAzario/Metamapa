package ar.edu.utn.frba.dds.models.entity.integracion;

import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoUniversalDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Component
public class FuenteProxyAdapter  implements IFuenteDatos{
    private final RestTemplate restTemplate;


    @Value("${api.fuentes.proxy.url}")
    private String url;

    public FuenteProxyAdapter(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public List<HechoUniversalDTO> obtenerDatos() {
        return Arrays.asList(restTemplate.getForObject(url+"/hechos", HechoUniversalDTO[].class));
    }

    @Override
    public List<String> getFuentesDisponibles() {
        return Arrays.asList(Objects.requireNonNull(restTemplate.getForObject(url + "/fuentes", String[].class)));
    }
}
