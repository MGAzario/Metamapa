package ar.edu.utn.frba.dds.models.entity.Mappers.hechosMappers;

import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoDinamicaDTO;
import ar.edu.utn.frba.dds.models.entity.Coordenada;
import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.repositories.ICategoriaRepository;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component("DINAMICA")
public class DinamicaHechoAdapter implements HechoAdapter {

    ICategoriaRepository categoriaRepository;
    IFuenteRepository fuenteRepository;

    public DinamicaHechoAdapter(ICategoriaRepository categoriaRepository, IFuenteRepository fuenteRepository) {
        this.categoriaRepository = categoriaRepository;
        this.fuenteRepository = fuenteRepository;
    }

    @Override
    public List<Hecho> mapToHechos(Object dtoArray, Fuente fuente) {
        HechoDinamicaDTO[] arr = (HechoDinamicaDTO[]) dtoArray;
        return Arrays.stream(arr)
                .map(dto -> {
                    Hecho h = new Hecho();
                    h.setUsuarioId(dto.getUsuarioId());
                    h.setTitulo(dto.getTitulo());
                    h.setDescripcion(dto.getDescripcion());
                    h.setCategoria(categoriaRepository.findByNombre(dto.getCategoria().getNombre()).get());
                    if (dto.getCoordenada() != null) {
                        h.setCoordenada(new Coordenada(dto.getCoordenada().getLatitud(), dto.getCoordenada().getLongitud()));
                    }
                    h.setFechaDelHecho(dto.getFechaDelHecho());
                    h.agregarFuente(fuente);
                    h.setImagenUrl(dto.getImagenUrl());
                    return h;
                }).toList();
    }
}