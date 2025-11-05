package ar.edu.utn.frba.dds.models.entity.consenso;



import ar.edu.utn.frba.dds.models.entity.Hecho;

import java.util.List;
import java.util.Set;


public interface IConsenso {
  List<Hecho> aplicar(List<Hecho> hecho);
}
