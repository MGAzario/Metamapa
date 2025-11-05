package ar.edu.utn.frba.dds.Services;

import ar.edu.utn.frba.dds.dtos.HechoDTO;
import ar.edu.utn.frba.dds.dtos.outputs.HechoOutputDto;
import ar.edu.utn.frba.dds.models.entities.Contenido;
import ar.edu.utn.frba.dds.models.entities.EstadoRevisionHecho;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.entities.Sugerencia;
import java.util.List;

public interface IContribuyenteService {
  public void subirHecho(HechoDTO hecho, Contenido tipo);
  public void editarHecho(Hecho hecho, HechoDTO hechoModificado);
  public boolean estaDentroDelPlazo(Hecho hecho);
  public Hecho buscarHechoPorId(Long id);
  public  List<HechoOutputDto> buscarHechosPorId(Long id);
  public  Long getcantcontribuyentes();
}
