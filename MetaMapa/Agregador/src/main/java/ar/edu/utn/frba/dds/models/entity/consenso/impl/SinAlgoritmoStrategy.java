package ar.edu.utn.frba.dds.models.entity.consenso.impl;

import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.entity.consenso.IConsenso;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class SinAlgoritmoStrategy implements IConsenso {
  @Override
  public List<Hecho> aplicar(List<Hecho> hechos) {
    // No hace nada, devuelve tal cual
    return hechos;
  }
}
