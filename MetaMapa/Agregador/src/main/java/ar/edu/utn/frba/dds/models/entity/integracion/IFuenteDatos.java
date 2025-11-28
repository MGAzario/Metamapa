package ar.edu.utn.frba.dds.models.entity.integracion
;

import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoUniversalDTO;

import java.util.List;

public interface IFuenteDatos {
    List<HechoUniversalDTO> obtenerDatos();
    List<String> getFuentesDisponibles();
}