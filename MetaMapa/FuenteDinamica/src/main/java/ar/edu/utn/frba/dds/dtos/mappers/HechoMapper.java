package ar.edu.utn.frba.dds.dtos.mappers;

import ar.edu.utn.frba.dds.dtos.outputs.CategoriaOutputDto;
import ar.edu.utn.frba.dds.dtos.outputs.CoordenadaOutputDto;
import ar.edu.utn.frba.dds.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.models.entities.Categoria;
import ar.edu.utn.frba.dds.models.entities.Coordenada;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import org.springframework.stereotype.Component;

@Component
public class HechoMapper {
  public HechoOutputDto toDto(Hecho hecho) {
    if (hecho == null) return null;

    HechoOutputDto dto = new HechoOutputDto();
    dto.setId(hecho.getId());
    dto.setTitulo(hecho.getTitulo());
    dto.setDescripcion(hecho.getDescripcion());
    dto.setCategoria(hecho.getCategoria().getNombre());
    dto.setCoordenada(toCoordenadaDto(hecho.getCoordenada()));
    dto.setFechaDelHecho(hecho.getFechaDelHecho());
    dto.setFechaCreacion(hecho.getFechaCreacion());
    dto.setEsAnonimo(hecho.getEsAnonimo());
    dto.setUbicacion(hecho.getUbicacion());
    dto.setEstadoRevision(
        hecho.getEstadoRevision() != null ? hecho.getEstadoRevision().name() : null
    );
    dto.setTipoContenido(
        hecho.getTipoContenido() != null ? hecho.getTipoContenido().name() : null
    );
    return dto;
  }

  private CategoriaOutputDto toCategoriaDto(Categoria categoria) {
    if (categoria == null) return null;
    CategoriaOutputDto dto = new CategoriaOutputDto();
    dto.setId(categoria.getId());
    dto.setNombre(categoria.getNombre());
    return dto;
  }

  private CoordenadaOutputDto toCoordenadaDto(Coordenada coordenada) {
    if (coordenada == null) return null;
    CoordenadaOutputDto dto = new CoordenadaOutputDto();
    dto.setLatitud(coordenada.getLatitud());
    dto.setLongitud(coordenada.getLongitud());
    return dto;
  }
}
