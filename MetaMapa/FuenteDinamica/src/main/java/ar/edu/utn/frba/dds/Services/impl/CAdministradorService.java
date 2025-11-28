package ar.edu.utn.frba.dds.Services.impl;

import ar.edu.utn.frba.dds.dtos.SugerenciaRequest;
import ar.edu.utn.frba.dds.dtos.mappers.HechoMapper;
import ar.edu.utn.frba.dds.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.dtos.outputs.HechosAceptadosDTO;
import ar.edu.utn.frba.dds.models.entities.EstadoSugerencia;
import ar.edu.utn.frba.dds.models.repositories.IAdministradorRepository;
import ar.edu.utn.frba.dds.Services.IAdministradorService;
import ar.edu.utn.frba.dds.models.entities.Administrador;
import ar.edu.utn.frba.dds.models.entities.EstadoRevisionHecho;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.entities.Sugerencia;
import ar.edu.utn.frba.dds.models.repositories.IHechosDinRepository;

import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CAdministradorService implements IAdministradorService {
  private static final Logger logger = LoggerFactory.getLogger(CAdministradorService.class);
  private final IHechosDinRepository repo;
  private final IAdministradorRepository adminRepo;
  private final HechoMapper hechoMapper;

  public CAdministradorService(IHechosDinRepository repo, IAdministradorRepository adminRepo, HechoMapper hechoMapper) {
    this.repo = repo;
    this.adminRepo = adminRepo;
    this.hechoMapper = hechoMapper;
  }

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

  // aceptar/rechazar
  @Override
  public void revisarHecho(Hecho hecho, EstadoRevisionHecho estado) {
      if (estado == EstadoRevisionHecho.RECHAZADO) {
          repo.deleteById(hecho.getId());
          return;
      }
      hecho.setEstadoRevision(estado);
      repo.save(hecho);
  }


  @Override
  @Transactional
  public void revisarConSugerencia(Long id, SugerenciaRequest request) {
    Hecho hecho = buscarHechoPorId(id);
    if (hecho == null) {
      throw new RuntimeException("Hecho no encontrado con ID: " + id);
    }

    if (request.getTexto() == null || request.getTexto().trim().isEmpty()) {
      throw new IllegalArgumentException("El texto de la sugerencia es obligatorio.");
    }

    String username = SecurityContextHolder.getContext().getAuthentication().getName();
    Administrador autor = adminRepo.findByUsername(username)
        .orElseThrow(() ->
            new RuntimeException("No se encontró un administrador con el username: " + username));

    Sugerencia sugerencia = new Sugerencia();
    sugerencia.setTexto(request.getTexto());
    sugerencia.setFecha(LocalDateTime.now());
    sugerencia.setAutor(autor);
    sugerencia.setEstado(EstadoSugerencia.ACEPTADA);

    hecho.agregarSugerencia(sugerencia);

    hecho.setEstadoRevision(EstadoRevisionHecho.ACEPTADO_CON_SUGERENCIA);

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

  @Override
  public List<HechosAceptadosDTO> getHechosAceptados(){
    List<Hecho> hechos = repo.findByEstadoRevision(EstadoRevisionHecho.ACEPTADO);
    List<HechosAceptadosDTO> hechosAceptados = new ArrayList<>();
    for (Hecho hecho : hechos) {
      hechosAceptados.add(hechoMapper.aceptadosToDto(hecho));
    }
    return hechosAceptados;
  }
}
