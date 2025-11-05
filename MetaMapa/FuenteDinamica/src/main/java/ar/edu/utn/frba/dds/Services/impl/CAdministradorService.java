package ar.edu.utn.frba.dds.Services.impl;

import ar.edu.utn.frba.dds.dtos.HechoDTO;
import ar.edu.utn.frba.dds.dtos.mappers.HechoMapper;
import ar.edu.utn.frba.dds.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.services.IAdministradorService;
import ar.edu.utn.frba.dds.models.entities.Administrador;
import ar.edu.utn.frba.dds.models.entities.EstadoRevisionHecho;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.entities.Sugerencia;
import ar.edu.utn.frba.dds.models.repositories.IHechosDinRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class CAdministradorService implements IAdministradorService {
  private static final Logger logger = LoggerFactory.getLogger(CAdministradorService.class);
  @Autowired
  private final IHechosDinRepository repo;
  @Autowired
  private HechoMapper hechoMapper;

  public CAdministradorService(IHechosDinRepository repo) {this.repo = repo;}

  @Override
  public HechoOutputDto buscarPorId(Long id) {
    if (id == null) return null;
    return repo.findById(id)
        .map(hechoMapper::toDto)
        .orElse(null);
  }

  //devuelve el hecho real
  @Override
  public Hecho buscarHechoPorId(Long id) {
    if (id == null) return null;
    return repo.findById(id).orElse(null);
  }

  @Override
  public List<HechoOutputDto> listarTodos() {
    return repo.findAll()
        .stream()
        .map(hechoMapper::toDto)
        .toList();
  }



  private Sugerencia crearSugerencia(Long id, String texto, Administrador autor) {
    return new Sugerencia(id, texto, LocalDateTime.now(), autor);
  }

  @Override
  public void revisarHecho(Hecho hecho, EstadoRevisionHecho nuevoEstado, Sugerencia sugerencia) {
    if (!validarSugerencia(nuevoEstado, sugerencia)) {
      return;
    }
    hecho.revisar(nuevoEstado);
    if (nuevoEstado == EstadoRevisionHecho.ACEPTADO_CON_SUGERENCIA) {
      hecho.agregarSugerencia(sugerencia);
    }
    repo.save(hecho);
  }
  @Override
  public List<HechoOutputDto> getHechosPendientes(){
    List<Hecho> hechos = repo.findByEstadoRevision(EstadoRevisionHecho.PENDIENTE);
    List<HechoOutputDto> hechosPendientes = new ArrayList<>();
    for (Hecho hecho : hechos) {
      hechosPendientes.add(hechoMapper.toDto(hecho));
    }
    return hechosPendientes;
  }

  private boolean validarSugerencia(EstadoRevisionHecho nuevoEstado, Sugerencia sugerencia) {
    if (nuevoEstado == EstadoRevisionHecho.ACEPTADO_CON_SUGERENCIA &&
        (sugerencia == null || sugerencia.getTexto() == null || sugerencia.getTexto().isEmpty())) {
      logger.error("Debe proporcionarse una sugerencia si se acepta con cambios.");
      return false;
    }
    return true;
  }
}
