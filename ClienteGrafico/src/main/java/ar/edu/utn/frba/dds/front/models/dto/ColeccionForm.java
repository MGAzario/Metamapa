package ar.edu.utn.frba.dds.front.models.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ColeccionForm {
    private String handle;
    private String titulo;
    private String descripcion;
    private String usuario;
    private List<CriterioSeleccionado> criteriosSeleccionados = new ArrayList<>();
    private List<Long> fuentes;
    private String algoritmoConsenso = "NINGUNO";
    //private LocalDate fecha;
}
