package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.dtos.HechoDTO;
import ar.edu.utn.frba.dds.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.models.entities.Administrador;
import ar.edu.utn.frba.dds.models.entities.EstadoRevisionHecho;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.entities.Sugerencia;
import java.util.List;

public interface IAdministradorService {
  public HechoOutputDto buscarPorId(Long id);
  public void revisarHecho(Hecho hecho, EstadoRevisionHecho nuevoEstado, Sugerencia sugerencia);
  public List<HechoOutputDto> listarTodos();
  public Hecho buscarHechoPorId(Long id);
  List<HechoOutputDto> getHechosPendientes();
}
