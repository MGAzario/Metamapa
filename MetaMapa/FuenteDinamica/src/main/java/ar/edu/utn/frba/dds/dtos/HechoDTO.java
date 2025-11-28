package ar.edu.utn.frba.dds.dtos;

import lombok.Data;

import java.time.LocalDate;
@Data
public class HechoDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private String ubicacion;
    private LocalDate fechaDelHecho;
    private LocalDate fechaCreacion;
    private String fuente;
    private String coordenada;
    private Double latitud;
    private Double longitud;
    private String imagenUrl;
    private String contenido;
    private Long contribuyente;
    private String nombreArchivo;
    private byte[] archivo;
}
