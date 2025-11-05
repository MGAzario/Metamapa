package ar.edu.utn.frba.dds.dtos.inputs;

import ar.edu.utn.frba.dds.models.entities.coleccionesYHechos.Coleccion;
import lombok.Data;

import java.util.Set;

@Data
public class StatsInputDTO {
    Set<Coleccion> colecciones;
}
