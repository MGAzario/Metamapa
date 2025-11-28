package ar.edu.utn.frba.dds.models;

import ar.edu.utn.frba.dds.models.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.models.impl.Hecho;

public interface iAdapterHechoOutput {
  Hecho adapter(HechoOutputDto dto);
}
