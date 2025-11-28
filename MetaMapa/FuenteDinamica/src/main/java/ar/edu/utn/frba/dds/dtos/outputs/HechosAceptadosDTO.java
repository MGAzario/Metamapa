package ar.edu.utn.frba.dds.dtos.outputs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HechosAceptadosDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private String ubicacion;
    private Double latitud;
    private Double longitud;
    private LocalDate fechaDelHecho;
    private LocalDate fechaCreacion;
    private String imagenUrl;
    private String tipoFuente;
}
