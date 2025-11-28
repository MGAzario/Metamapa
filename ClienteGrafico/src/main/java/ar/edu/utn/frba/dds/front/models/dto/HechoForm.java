package ar.edu.utn.frba.dds.front.models.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class HechoForm {
    private String titulo;
    private String categoria;
    private String ubicacion;
    private String direccion;
    private Double latitud;
    private Double longitud;
    private LocalDate fechaDelHecho;
    private String descripcion;
    private String fuente;
    private Contenido contenido;

    private MultipartFile archivoMultimedia; // <-- opcional
}
