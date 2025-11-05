package ar.edu.utn.frba.dds.dtos.outputs;

import com.opencsv.bean.CsvBindByName;
import lombok.Data;
import com.opencsv.bean.CsvDate;
import java.time.LocalDate;

@Data

public class HechoCSVDTO {

    @CsvBindByName(column = "Título")
    private String titulo;

    @CsvBindByName(column = "Descripción")
    private String descripcion;

    @CsvBindByName(column = "Categoría")
    private String categoria;  // solo el nombre, no la entidad

    @CsvBindByName(column = "Latitud")
    private Double latitud;

    @CsvBindByName(column = "Longitud")
    private Double longitud;

    @CsvBindByName(column = "Fecha del hecho")
    @CsvDate("dd/MM/yyyy")
    private LocalDate fechaDelHecho;

    // Getters y Setters
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }

    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }

    public LocalDate getFechaDelHecho() { return fechaDelHecho; }
    public void setFechaDelHecho(LocalDate fechaDelHecho) { this.fechaDelHecho = fechaDelHecho; }
}