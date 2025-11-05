package ar.edu.utn.frba.dds.Services.impl;

import ar.edu.utn.frba.dds.Services.IContribuyenteService;
import ar.edu.utn.frba.dds.dtos.HechoDTO;
import ar.edu.utn.frba.dds.models.entities.*;
import ar.edu.utn.frba.dds.models.repositories.ICategoriaRepository;
import ar.edu.utn.frba.dds.dtos.mappers.HechoMapper;
import ar.edu.utn.frba.dds.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.models.repositories.IHechosDinRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


@Service
public class CContribuyenteService implements IContribuyenteService {
  private static final Logger logger = LoggerFactory.getLogger(CContribuyenteService.class);
  @Autowired
  private IHechosDinRepository repo;
  @Autowired
  private ICategoriaRepository cRepo;
  @Value("${hecho.plazo.edicion}")
  private int plazoEdicion;
  @Autowired
  HechoMapper hechoMapper;

  @Override
  public void subirHecho(HechoDTO hecho, Contenido tipo) {
      Hecho h = new Hecho();
      h.setUsuarioId(hecho.getContribuyente());
      h.setTitulo(hecho.getTitulo());
      h.setDescripcion(hecho.getDescripcion());
      h.setUbicacion(hecho.getUbicacion());
      List<Categoria> categorias = cRepo.findAll();
      if (categorias.stream().map(Categoria::getNombre).toList().contains(hecho.getCategoria())) {
          h.setCategoria(cRepo.findByNombre(hecho.getCategoria()));
      } else{
          Categoria categoria = new Categoria();
          categoria.setNombre(hecho.getCategoria());
          h.setCategoria(categoria);
      }
      h.setFechaDelHecho(hecho.getFechaDelHecho());
      h.setFechaCreacion(LocalDate.now());
        //TODO CHEQUEAR CONTENIDO MULTIMEDIA Y TODA ESA WAEA
    repo.save(h);
  }

  @Override
  public boolean estaDentroDelPlazo(Hecho hecho) {
    return ChronoUnit.DAYS.between(hecho.getFechaCreacion(), LocalDate.now()) <= plazoEdicion;
  }

  @Override
  public void editarHecho(Hecho hecho, HechoDTO hechoModificado) {
    if (!hecho.esEditable()) {
      logger.error("No se pueden modificar hechos anónimos");
      return;
    }
    if (estaDentroDelPlazo(hecho)) {
      hecho.setTitulo(hechoModificado.getTitulo());
      hecho.setDescripcion(hechoModificado.getDescripcion());
      hecho.setFechaDelHecho(hechoModificado.getFechaDelHecho());
      //hecho.setTipoContenido(hechoModificado.getTipoContenido());
      Categoria categoria = cRepo.findByNombre(hechoModificado.getCategoria());
      if(categoria != null){
        hecho.setCategoria(categoria);
      } else{
        Categoria cat = new Categoria();
        cat.setNombre(hechoModificado.getCategoria());
        categoria = cRepo.save(cat);
        hecho.setCategoria(categoria);
      }

      repo.save(hecho);
    } else {
      logger.error("No se pueden modificar hechos con más de {} días de publicación", plazoEdicion);
    }
  }

  @Override
  public Hecho buscarHechoPorId(Long id) {
    return repo.findById(id).orElse(null);
  }

  @Override
  public List<HechoOutputDto> buscarHechosPorId(Long id) {
    List<Hecho> hechos = new ArrayList<>();
    hechos = repo.findByUsuarioId(id);
    List<HechoOutputDto> hechosDto = new ArrayList<>();
    for(Hecho h : hechos) {
      hechosDto.add(hechoMapper.toDto(h));
    }
    return hechosDto;
  }
  @Override
  public Long getcantcontribuyentes(){
      return repo.contarUsuariosDistintos();
  }
}