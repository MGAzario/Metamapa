package ar.edu.utn.frba.dds.models.entity.Mappers.hechosMappers;

import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoEstaticaDTO;
import ar.edu.utn.frba.dds.models.entity.Categoria;
import ar.edu.utn.frba.dds.models.entity.Coordenada;
import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.repositories.ICategoriaRepository;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component("ESTATICA")
public class EstaticaHechoAdapter implements HechoAdapter {
    ICategoriaRepository categoriaRepository;
    IFuenteRepository fuenteRepository;

    public EstaticaHechoAdapter(ICategoriaRepository categoriaRepository, IFuenteRepository fuenteRepository) {
        this.categoriaRepository = categoriaRepository;
        this.fuenteRepository = fuenteRepository;
    }

    @Override
    public List<Hecho> mapToHechos(Object dtoArray, Fuente fuente) {
        HechoEstaticaDTO[] arr = (HechoEstaticaDTO[]) dtoArray;
        return Arrays.stream(arr)
                .map(dto -> {
                    Hecho h = new Hecho();
                    h.setTitulo(dto.getTitulo());
                    h.setDescripcion(dto.getDescripcion());
                    Categoria categoria = categoriaRepository.findByNombre(dto.getCategoria()).get();
                    if(categoria != null){
                        h.setCategoria(categoria);
                    } else{
                        Categoria cat = new Categoria();
                        cat.setNombre(dto.getCategoria());
                        categoria = categoriaRepository.save(cat);
                        h.setCategoria(categoria);
                    }
                    h.setCoordenada(new Coordenada(dto.getLatitud(),dto.getLongitud()));
                    h.setFechaDelHecho(dto.getFechaDelHecho());
                    h.setFechaCreacion(dto.getFechaCreacion());
                    h.agregarFuente(fuente);
                    return h;
                }).toList();
    }
}