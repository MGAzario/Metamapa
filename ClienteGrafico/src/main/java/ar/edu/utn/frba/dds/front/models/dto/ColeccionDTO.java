package ar.edu.utn.frba.dds.front.models.dto;

import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class ColeccionDTO {
    private String titulo;
    private String descripcion;
    private String handle;
    private String algoritmoConsenso = "NINGUNO";
    private List<CriterioSeleccionado> criterioSeleccionados;
    private List<Long> fuentes;
}
