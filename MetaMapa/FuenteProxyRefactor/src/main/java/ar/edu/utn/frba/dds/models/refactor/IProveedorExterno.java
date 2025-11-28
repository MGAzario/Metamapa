package ar.edu.utn.frba.dds.models.refactor;

import ar.edu.utn.frba.dds.models.dtos.outputs.HechoOutputDto;

import java.util.List;

public interface IProveedorExterno {
    List<HechoOutputDto> obtenerDatos();
    String getNombreProveedor();
}
