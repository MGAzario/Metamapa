package ar.edu.utn.frba.dds.models.entity.Mappers.hechosMappers;

import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Hecho;

import java.util.List;

public interface HechoAdapter {
    List<Hecho> mapToHechos(Object dtoArray, Fuente fuente);
}
