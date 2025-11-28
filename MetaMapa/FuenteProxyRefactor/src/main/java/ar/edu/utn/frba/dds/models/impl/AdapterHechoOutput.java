package ar.edu.utn.frba.dds.models.impl;
import ar.edu.utn.frba.dds.models.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.models.iAdapterHechoOutput;


public class AdapterHechoOutput implements iAdapterHechoOutput {
  @Override
  public Hecho adapter(HechoOutputDto dto){
    Hecho hecho = new Hecho();
    hecho.setId(dto.getId());
    hecho.setTitulo(dto.getTitulo());
    hecho.setDescripcion(dto.getDescripcion());
    hecho.setCategorias(dto.getCategorias());
    hecho.setLatitud(dto.getLatitud());
    hecho.setLongitud(dto.getLongitud());
    hecho.setFechaDelHecho(dto.getFechaDelHecho());
    hecho.setFechaCreacion(dto.getFechaCreacion());

    return hecho;
  }
}
