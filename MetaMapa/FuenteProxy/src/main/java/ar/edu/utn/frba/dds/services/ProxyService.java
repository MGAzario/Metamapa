package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.models.dtos.outputs.HechoOutputDto;

import java.util.List;

public interface ProxyService {
    public List<HechoOutputDto> obtenerHechos();
    public List<String> obtenerFuentes();
}
