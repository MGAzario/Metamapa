package ar.edu.utn.frba.dds.dtos.request.Hechos;

import java.time.LocalDate;
import lombok.Data;

@Data
public class HechoDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private String ubicacion;
    private LocalDate fechaDelHecho;
    private LocalDate fechaCreacion;
    private String fuente;
    //private String coordenada;
    private Double latitud;
    private Double longitud;
    private String imagenUrl;
    private String contenido;

    private String nombreArchivo;
    private byte[] archivo;
}
