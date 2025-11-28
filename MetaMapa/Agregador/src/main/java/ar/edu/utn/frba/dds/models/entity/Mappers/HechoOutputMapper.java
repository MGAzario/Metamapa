package ar.edu.utn.frba.dds.models.entity.Mappers;

import ar.edu.utn.frba.dds.dtos.response.HechoOutputDTO;
import ar.edu.utn.frba.dds.models.entity.Categoria;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HechoOutputMapper {

    public HechoOutputDTO toDto(Hecho h) {
        HechoOutputDTO dto = new HechoOutputDTO();
        dto.setId(h.getId());
        dto.setTitulo(h.getTitulo());
        dto.setDescripcion(h.getDescripcion());
        dto.setCoordenada(h.getCoordenada());
        dto.setFechaDelHecho(h.getFechaDelHecho());
        dto.setFechaCreacion(h.getFechaCreacion());
        //dto.setCurado(Boolean.TRUE.equals(h.isCurado()));
        dto.setCategoria(h.getCategoria().getNombre());
        dto.setImagenUrl(h.getImagenUrl());
        return dto;
    }
}