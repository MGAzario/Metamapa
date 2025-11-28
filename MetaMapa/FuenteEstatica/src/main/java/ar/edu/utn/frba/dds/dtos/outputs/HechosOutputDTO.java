package ar.edu.utn.frba.dds.dtos.outputs;

import lombok.Data;
import java.time.LocalDate;

@Data
//TODO RENOMBRAR A HechoOutputDTO
public class HechosOutputDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private LocalDate fechaDelHecho;
    private LocalDate fechaCreacion;
    private String tipoFuente = "Fuente Estatica";

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public Double getLatitud() {
        return latitud;
    }

    public void setLatitud(Double latitud) {
        this.latitud = latitud;
    }

    public Double getLongitud() {
        return longitud;
    }

    public void setLongitud(Double longitud) {
        this.longitud = longitud;
    }

    public LocalDate getFechaDelHecho() {
        return fechaDelHecho;
    }

    public void setFechaDelHecho(LocalDate fechaDelHecho) {
        this.fechaDelHecho = fechaDelHecho;
    }

    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
