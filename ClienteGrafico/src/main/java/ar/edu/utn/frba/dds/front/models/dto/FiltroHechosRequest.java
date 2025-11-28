package ar.edu.utn.frba.dds.front.models.dto;

import lombok.Data;

@Data
public class FiltroHechosRequest extends HechoFiltro {
    private String handle;
    private int page;
    private int pageSize;
    private String modoNavegacion;
}