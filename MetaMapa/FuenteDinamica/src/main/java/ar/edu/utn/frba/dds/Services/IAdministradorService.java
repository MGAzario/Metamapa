package ar.edu.utn.frba.dds.Services;

import ar.edu.utn.frba.dds.dtos.SugerenciaRequest;
import ar.edu.utn.frba.dds.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.dtos.outputs.HechosAceptadosDTO;
import ar.edu.utn.frba.dds.models.entities.EstadoRevisionHecho;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.entities.Sugerencia;
import java.util.List;

public interface IAdministradorService {
  public HechoOutputDto buscarPorId(Long id);
  public void revisarHecho(Hecho hecho, EstadoRevisionHecho nuevoEstado);
  public List<HechoOutputDto> listarTodos();
  public Hecho buscarHechoPorId(Long id);
  List<HechoOutputDto> getHechosPendientes();
  public void revisarConSugerencia(Long id, SugerenciaRequest request);
  public List<HechosAceptadosDTO> getHechosAceptados();
}
