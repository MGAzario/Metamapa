package ar.edu.utn.frba.dds.dtos.request;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ColeccionForm {
    private String titulo;
    private String descripcion;
    private String handle;
    private String algoritmoConsenso;
    private List<CriterioSeleccionado> criteriosSeleccionados = new ArrayList<>();
    private List<Long> fuentes;
    //private LocalDate fecha;

}
