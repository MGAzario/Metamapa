package ar.edu.utn.frba.dds.front.models.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Data
public class HechoDTO { //TODO chequear que datos van y cuales no (como manejar el tema de multimedia tmb)
    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private String ubicacion;
    private LocalDate fechaDelHecho;
    private LocalDate fechaCreacion;
    private String fuente;
    private Double latitud;
    private Double longitud;
    private String imagenUrl;
    private String contenido;
    private String handle;
    private Long contribuyente;
    private String nombreArchivo;
    private byte[] archivo;
    private SugerenciaResponse sugerencia;

    public boolean isReciente() {
        if (this.fechaCreacion == null) return false;
        return ChronoUnit.DAYS.between(this.fechaCreacion, LocalDate.now()) <= 7;
    }

    public boolean getReciente() {
        return isReciente();
    }
}