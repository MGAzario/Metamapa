package ar.edu.utn.frba.dds.Services.impl;

import ar.edu.utn.frba.dds.Services.IContribuyenteService;
import ar.edu.utn.frba.dds.dtos.GeorefDireccionDTO;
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
  private final GeorefService georefService;

  @Autowired
  private IHechosDinRepository repo;
  @Autowired
  private ICategoriaRepository cRepo;
  @Value("${hecho.plazo.edicion}")
  private int plazoEdicion;
  @Autowired
  HechoMapper hechoMapper;

    public CContribuyenteService(GeorefService georefService) {
        this.georefService = georefService;
    }

    @Override
  public void subirHecho(HechoDTO hecho, Contenido tipo) {
      Hecho h = new Hecho();
      h.setUsuarioId(hecho.getContribuyente() != null ? hecho.getContribuyente() : null);
      h.setTitulo(hecho.getTitulo());
      h.setDescripcion(hecho.getDescripcion());
      h.setUbicacion(hecho.getUbicacion());
      h.setImagenUrl(hecho.getImagenUrl());
      List<Categoria> categorias = cRepo.findAll();
      if (categorias.stream().map(Categoria::getNombre).toList().contains(hecho.getCategoria())) {
          h.setCategoria(cRepo.findByNombre(hecho.getCategoria()));
      } else{
          Categoria categoria = new Categoria();
          categoria.setNombre(hecho.getCategoria());
          h.setCategoria(categoria);
      }

      if (hecho.getLatitud() != null && hecho.getLongitud() != null) {
          h.setCoordenada(new Coordenada(hecho.getLatitud(), hecho.getLongitud()));
      } else {

          boolean coordsSet = false;
          if (hecho.getCoordenada() != null && !hecho.getCoordenada().isBlank()) {
              try {
                  String[] parts = hecho.getCoordenada().split(",");
                  if (parts.length >= 2) {
                      Double lat = Double.parseDouble(parts[0].trim());
                      Double lon = Double.parseDouble(parts[1].trim());
                      h.setCoordenada(new Coordenada(lat, lon));
                      coordsSet = true;
                  }
              } catch (NumberFormatException ex) {
                  logger.warn("coordenada no parseable: {}", hecho.getCoordenada());
              }
          }

          if (!coordsSet) {
              String textoUbicacion = hecho.getUbicacion();
              if (textoUbicacion != null && !textoUbicacion.isBlank()) {
                  try {

                      List<GeorefDireccionDTO> candidatos = georefService.buscarDirecciones(textoUbicacion, 1);

                      if (candidatos != null && !candidatos.isEmpty()) {
                          GeorefDireccionDTO best = candidatos.get(0);
                          if (best.getLat() != null && best.getLon() != null) {
                              h.setCoordenada(new Coordenada(best.getLat(), best.getLon()));
                              coordsSet = true;
                          }
                      }
                  } catch (Exception ex) {
                      logger.warn("Error resolviendo coords con Georef para '{}': {}", textoUbicacion, ex.getMessage());
                  }
              }
          }

          if (!coordsSet) {
              throw new IllegalArgumentException("No se pudieron obtener coordenadas para la ubicación. Por favor seleccioná una localidad sugerida.");
          }
      }


      h.setFechaDelHecho(hecho.getFechaDelHecho());
      h.setFechaCreacion(LocalDate.now());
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