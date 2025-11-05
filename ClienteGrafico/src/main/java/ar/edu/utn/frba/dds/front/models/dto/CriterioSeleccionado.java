package ar.edu.utn.frba.dds.front.models.dto;

import lombok.Data;

@Data
public class CriterioSeleccionado {
    private String tipo;
    private String fechaDesde;
    private String fechaHasta;
    private String categoria;
    private String ubicacion;
}
