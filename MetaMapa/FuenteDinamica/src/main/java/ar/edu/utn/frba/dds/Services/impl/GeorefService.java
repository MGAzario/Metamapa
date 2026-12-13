package ar.edu.utn.frba.dds.Services.impl;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.dtos.GeorefDireccionDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class GeorefService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public GeorefService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.baseUrl("https://apis.datos.gob.ar/georef/api").build();
        this.objectMapper = objectMapper;
    }

    public List<GeorefDireccionDTO> buscarDirecciones(String texto, int max) {
        try {
            String path = "/localidades?nombre="
                    + UriUtils.encode(texto, StandardCharsets.UTF_8)
                    + "&campos=id,nombre,provincia,centroide"
                    + "&max=" + max;

            String json = webClient.get()
                    .uri(path)
                    .retrieve()
                    .onStatus(
                            status -> !status.is2xxSuccessful(),
                            clientResponse -> clientResponse.bodyToMono(String.class)
                                    .flatMap(body -> {
                                        log.error("Error Georef: status=" + clientResponse.statusCode() + " body=" + body);
                                        return Mono.error(new RuntimeException("Error remoto"));
                                    })
                    )
                    .bodyToMono(String.class)
                    .block();

            if (json == null || json.isBlank()) return List.of();

            JsonNode root = objectMapper.readTree(json);

            JsonNode nodes = root.has("localidades") ? root.get("localidades")
                    : root.has("resultados") ? root.get("resultados")
                    : null;

            if (nodes == null || !nodes.isArray()) return List.of();

            List<GeorefDireccionDTO> out = new ArrayList<>();
            for (JsonNode n : nodes) {
                GeorefDireccionDTO dto = new GeorefDireccionDTO();


                if (n.has("nombre")) dto.setLocalidad(n.get("nombre").asText(null));


                if (n.has("provincia") && n.get("provincia").has("nombre")) {
                    dto.setProvincia(n.get("provincia").get("nombre").asText(null));
                } else if (n.has("ubicacion") && n.get("ubicacion").has("provincia") && n.get("ubicacion").get("provincia").has("nombre")) {
                    dto.setProvincia(n.get("ubicacion").get("provincia").get("nombre").asText(null));
                }


                boolean coordsSet = false;
                if (n.has("centroide")) {
                    JsonNode c = n.get("centroide");
                    if (c.has("lat") && c.has("lon") && c.get("lat").isNumber() && c.get("lon").isNumber()) {
                        dto.setLat(c.get("lat").asDouble());
                        dto.setLon(c.get("lon").asDouble());
                        coordsSet = true;
                    }
                }
                if (!coordsSet && n.has("ubicacion") && n.get("ubicacion").has("centroide")) {
                    JsonNode c = n.get("ubicacion").get("centroide");
                    if (c.has("lat") && c.has("lon") && c.get("lat").isNumber() && c.get("lon").isNumber()) {
                        dto.setLat(c.get("lat").asDouble());
                        dto.setLon(c.get("lon").asDouble());
                        coordsSet = true;
                    }
                }

                if (!coordsSet && n.has("lat") && n.has("lon") && n.get("lat").isNumber() && n.get("lon").isNumber()) {
                    dto.setLat(n.get("lat").asDouble());
                    dto.setLon(n.get("lon").asDouble());
                    coordsSet = true;
                }


                String localidad = dto.getLocalidad() != null ? dto.getLocalidad() : "";
                String provincia = dto.getProvincia() != null ? dto.getProvincia() : "";
                String descripcion;
                if (!localidad.isBlank() && !provincia.isBlank()) {
                    descripcion = localidad + " - " + provincia;
                } else if (!localidad.isBlank()) {
                    descripcion = localidad;
                } else if (!provincia.isBlank()) {
                    descripcion = provincia;
                } else {
                    descripcion = "";
                }
                dto.setDireccion(descripcion);

                dto.setRaw(n.toString());
                out.add(dto);
            }


            Map<String, GeorefDireccionDTO> unique = new LinkedHashMap<>();
            for (GeorefDireccionDTO d : out) {
                String key = (d.getLocalidad() == null ? "" : d.getLocalidad().trim().toUpperCase())
                        + "|" + (d.getProvincia() == null ? "" : d.getProvincia().trim().toUpperCase());
                unique.putIfAbsent(key, d);
            }

            return new ArrayList<>(unique.values());
        } catch (Exception e) {
            log.error("Excepción llamando a Georef: " + e.getMessage());
            return List.of();
        }
    }
}