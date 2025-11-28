package ar.edu.utn.frba.dds.dtos.response;

import java.util.List;

import ar.edu.utn.frba.dds.models.entity.Coordenada;
import lombok.Data;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class HechoOutputDTO {
    Long id;
    String titulo;
    String descripcion;
    LocalDate fechaDelHecho;
    LocalDate fechaCreacion;
    Coordenada coordenada;
    //Boolean curado=false;
    String categoria; // mando nombres de las categorias en vez de id
    String imagenUrl;
}


