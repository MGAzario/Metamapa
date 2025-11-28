package ar.edu.utn.frba.dds.models.entity.integracion;

import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoUniversalDTO;
import ar.edu.utn.frba.dds.dtos.response.HechoOutputDTO;
import ar.edu.utn.frba.dds.models.entity.Categoria;
import ar.edu.utn.frba.dds.models.entity.Coordenada;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.repositories.ICategoriaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class HechosMapper {

    private final ICategoriaRepository categoriaRepository;

    public HechosMapper(ICategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public Hecho toEntity(HechoUniversalDTO dto, Categoria categoriaYaBuscada) {
        if (dto == null) return null;

        Hecho entity = new Hecho();

        // Mapeo simple
        entity.setTitulo(dto.getTitulo());
        entity.setDescripcion(dto.getDescripcion());
        entity.setImagenUrl(dto.getImagenUrl());
        entity.setFechaDelHecho(dto.getFechaDelHecho());
        entity.setFechaCreacion(dto.getFechaCreacion());

        // Mapeo de Coordenada
        if (dto.getLatitud() != null && dto.getLongitud() != null) {
            Coordenada coord = new Coordenada();
            coord.setLatitud(dto.getLatitud());
            coord.setLongitud(dto.getLongitud());
            entity.setCoordenada(coord);
        }

        entity.setCategoria(categoriaYaBuscada);

        return entity;
    }
    public void updateEntity(Hecho entity, HechoUniversalDTO dto, Categoria categoriaYaBuscada) {
        if (dto == null || entity == null) return;

        if (dto.getTitulo() != null) entity.setTitulo(dto.getTitulo());
        if (dto.getDescripcion() != null) entity.setDescripcion(dto.getDescripcion());
        if (dto.getImagenUrl() != null) entity.setImagenUrl(dto.getImagenUrl());
        if (dto.getFechaDelHecho() != null) entity.setFechaDelHecho(dto.getFechaDelHecho());

        if (dto.getLatitud() != null && dto.getLongitud() != null) {
            if (entity.getCoordenada() == null) {
                entity.setCoordenada(new Coordenada());
            }
            entity.getCoordenada().setLatitud(dto.getLatitud());
            entity.getCoordenada().setLongitud(dto.getLongitud());
        }

        // Solo actualizamos la categoría si viene una nueva válida
        if (categoriaYaBuscada != null) {
            entity.setCategoria(categoriaYaBuscada);
        }
    }

    public HechoOutputDTO toOutputDTO(Hecho entity) {
        if (entity == null) return null;

        HechoOutputDTO dto = new HechoOutputDTO();

        dto.setId(entity.getId());
        dto.setTitulo(entity.getTitulo());
        dto.setDescripcion(entity.getDescripcion());
        dto.setFechaDelHecho(entity.getFechaDelHecho());
        dto.setFechaCreacion(entity.getFechaCreacion());
        dto.setImagenUrl(entity.getImagenUrl());

        if (entity.getCoordenada() != null) {
            dto.setCoordenada(entity.getCoordenada());
        }

        // Null check crítico para evitar el error que tenías antes
        if (entity.getCategoria() != null) {
            dto.setCategoria(entity.getCategoria().getNombre());
        } else {
            dto.setCategoria("Sin Categoría");
        }
        return dto;
    }

    public List<HechoOutputDTO> mapToOutput(List<Hecho> entities) {
        return entities.stream()
                .map(this::toOutputDTO)
                .collect(Collectors.toList());
    }

    public Hecho toEntity(HechoUniversalDTO dto) {
        if (dto == null) return null;
        Categoria categoria = null;
        if(dto.getCategoria() != null) {
            categoria = categoriaRepository.findByNombre(dto.getCategoria())
                    .orElseGet(() -> {
                        Categoria nueva = new Categoria();
                        nueva.setNombre(dto.getCategoria());
                        return categoriaRepository.save(nueva);
                    });
        }
        return toEntity(dto, categoria);
    }
}