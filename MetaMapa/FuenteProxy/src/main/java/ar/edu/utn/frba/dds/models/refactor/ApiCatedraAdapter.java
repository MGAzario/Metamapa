package ar.edu.utn.frba.dds.models.refactor;

import ar.edu.utn.frba.dds.models.dtos.inputs.CatedraDesastresWrapper;
import ar.edu.utn.frba.dds.models.dtos.inputs.HechoInputDTOCatedra;
import ar.edu.utn.frba.dds.models.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.models.impl.CatedraLoginResponse;
import ar.edu.utn.frba.dds.models.impl.LoginRequest;
import ar.edu.utn.frba.dds.models.impl.LoginResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import reactor.core.publisher.Mono;
import java.util.concurrent.atomic.AtomicInteger;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ApiCatedraAdapter implements IProveedorExterno {
    private static final int CONCURRENCIA = 20;
    @Value("${api.catedra.url}")
    private String urlBase;

    @Value("${api.catedra.user}")
    private String mail;

    @Value("${api.catedra.password}")
    private String password;

    private final WebClient webClient;

    public ApiCatedraAdapter(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public List<HechoOutputDto> obtenerDatos() {
        String token = obtenerToken();
        if (token == null) return List.of();

        List<HechoOutputDto> resultadoFinal = new ArrayList<>();
        long inicio = System.currentTimeMillis();

        try {
            CatedraDesastresWrapper primeraPagina = fetchPagina(1, token).block();

            if (primeraPagina != null && primeraPagina.getData() != null) {
                // Guardamos los datos de la pag 1
                resultadoFinal.addAll(mapear(primeraPagina.getData()));

                int totalPaginas = primeraPagina.getLastPage();
                System.out.println("Total páginas a procesar: " + totalPaginas);

                // PASO 2: Si hay más páginas, las traemos en PARALELO
                if (totalPaginas > 1) {

                    List<HechoOutputDto> restoDePaginas = Flux.range(2, totalPaginas - 1) // Crea flujo: 2, 3, 4... 588
                            .flatMap(numeroPagina -> {
                                // Por cada número, llamamos a la API
                                // .onErrorResume evita que 1 error corte todo el proceso
                                return fetchPagina(numeroPagina, token)
                                        .map(wrapper -> mapear(wrapper.getData()))
                                        .onErrorResume(e -> {
                                            System.err.println("Error en pag " + numeroPagina + ": " + e.getMessage());
                                            return Mono.just(new ArrayList<>()); // Retornar lista vacía si falla
                                        });
                            }, CONCURRENCIA) // <--- AQUÍ ESTÁ LA MAGIA: Solo 'CONCURRENCIA' hilos a la vez

                            .flatMap(lista -> Flux.fromIterable(lista)) // Aplanamos la lista de listas
                            .collectList() // Juntamos todo en una gran lista final
                            .block(); // Esperamos a que terminen todas

                    if (restoDePaginas != null) {
                        resultadoFinal.addAll(restoDePaginas);
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error fatal en carga masiva: " + e.getMessage());
        }

        System.out.println("Carga finalizada. Total: " + resultadoFinal.size() + " en " + (System.currentTimeMillis() - inicio) + "ms");
        return resultadoFinal;
    }

    private Mono<CatedraDesastresWrapper> fetchPagina(int pagina, String token) {
        return webClient.get()
                .uri(urlBase + "/desastres?page=" + pagina)
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .bodyToMono(CatedraDesastresWrapper.class);
    }


    @Override
    public String getNombreProveedor() {
        return "ApiCatedra";
    }

    private String obtenerToken() {
        String loginUrl = urlBase + "/login";
        LoginRequest request = new LoginRequest(mail, password);

        try {
            CatedraLoginResponse response = webClient.post()
                    .uri(loginUrl)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(CatedraLoginResponse.class)
                    .block();

            if (response != null && response.getData() != null) {
                return response.getData().getAccessToken();
            }
        } catch (Exception e) {
            System.err.println("Error Auth Cátedra: " + e.getMessage());
        }
        return null;
    }

    private List<HechoOutputDto> mapear(List<HechoInputDTOCatedra> inputList) {
        return inputList.stream()
                .map(input -> {
                    HechoOutputDto output = new HechoOutputDto();
                    output.setTitulo(input.getTitulo());
                    output.setDescripcion(input.getDescripcion());
                    output.setCategoria(input.getCategoria());
                    output.setLatitud(input.getLatitud());
                    output.setLongitud(input.getLongitud());

                    // Parseo seguro de Fechas (UTC)
                    output.setFechaDelHecho(parsearFecha(input.getFechaHecho()));
                    output.setFechaCreacion(parsearFecha(input.getFechaCreacion()));

                    // Firma del origen (CRÍTICO para el Agregador)
                    output.setTipoFuente(this.getNombreProveedor());

                    return output;
                })
                .collect(Collectors.toList());
    }

    private LocalDate parsearFecha(String fechaIso) {
        if (fechaIso == null) return LocalDate.now();
        try {
            return Instant.parse(fechaIso).atZone(ZoneId.of("UTC")).toLocalDate();
        } catch (Exception e) {
            return LocalDate.now();
        }
    }
}