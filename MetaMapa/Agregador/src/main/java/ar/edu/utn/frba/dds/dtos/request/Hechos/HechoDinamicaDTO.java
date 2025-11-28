package ar.edu.utn.frba.dds.dtos.request.Hechos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class HechoDinamicaDTO{
    private Long id;
    private String titulo;
    private String descripcion;
    private CategoriaInputDTO categoria;
    private CoordenadaInputDTO coordenada;
    private LocalDate fechaDelHecho;
    private Boolean esAnonimo;
    private String estadoRevision;
    private String tipoContenido;
    private Long usuarioId;
    private String imagenUrl;
}