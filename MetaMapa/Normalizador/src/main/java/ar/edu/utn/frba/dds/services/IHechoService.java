package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.models.entities.Hecho;
import java.util.List;
import java.util.Optional;

public interface IHechoService {
  public Hecho guardarHecho(Hecho hecho);
  public List<Hecho> listarHechos();
  public Optional<Hecho> buscarPorId(Long id);
}
