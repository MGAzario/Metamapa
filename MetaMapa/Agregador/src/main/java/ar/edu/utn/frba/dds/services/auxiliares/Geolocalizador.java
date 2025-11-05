package ar.edu.utn.frba.dds.services.auxiliares;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriUtils;
import org.springframework.http.HttpHeaders;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Component
public class Geolocalizador {
    private final RestTemplate restTemplate = new RestTemplate();

    public Optional<Coordenadas> obtenerCoordenadas(String ubicacion) {
        String url = "https://nominatim.openstreetmap.org/search?q=" +
                UriUtils.encode(ubicacion, StandardCharsets.UTF_8) +
                "&format=json&limit=1";

        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "MetaMapa-TP/1.0");

        HttpEntity<HttpHeaders> entity = new HttpEntity<>(headers);

        ResponseEntity<NominatimResponse[]> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, NominatimResponse[].class
        );

        NominatimResponse[] resultados = response.getBody();

        if (resultados != null && resultados.length > 0) {
            double lat = Double.parseDouble(resultados[0].lat);
            double lon = Double.parseDouble(resultados[0].lon);
            return Optional.of(new Coordenadas(lat, lon));
        }

        return Optional.empty();
    }

    private static class NominatimResponse {
        public String lat;
        public String lon;
    }

    public record Coordenadas(double latitud, double longitud) {}
}
