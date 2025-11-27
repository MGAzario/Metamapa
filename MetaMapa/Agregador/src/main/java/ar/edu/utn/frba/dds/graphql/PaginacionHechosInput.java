package ar.edu.utn.frba.dds.graphql;

public record PaginacionHechosInput(
        Integer page,
        Integer pageSize,
        String handle,
        String modoNavegacion,
        String desde,
        String hasta,
        Long catId,
        String catNombre,
        Long fuenteId,
        String fuenteNombre,
        String ubicTxt,
        Double lat,
        Double lon,
        Double radioKm
) {}
