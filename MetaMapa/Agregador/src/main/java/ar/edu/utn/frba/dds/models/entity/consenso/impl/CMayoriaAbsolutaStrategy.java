package ar.edu.utn.frba.dds.models.entity.consenso.impl;


import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.entity.consenso.IConsenso;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
@Getter
@Setter
@Component("mayoriaAbsolutaStrategy")
public class CMayoriaAbsolutaStrategy  implements IConsenso {
  private IFuenteRepository fuenteRepository;
  private final String nombre = "Mayoria Absoluta";

  @Autowired
  public CMayoriaAbsolutaStrategy(IFuenteRepository fuenteRepository) {
    this.fuenteRepository = fuenteRepository;
  }

  @Override
  public List<Hecho> aplicar(List<Hecho> hechosColeccion) {
    List<Fuente> fuentes = fuenteRepository.findAll();

    // Lista donde guardaremos los hechos curados (presentes en todas las fuentes)
    List<Hecho> hechosCurados = new ArrayList<>();

    for (Hecho hecho : hechosColeccion) {
      boolean apareceEnTodas = true;

      for (Fuente fuente : fuentes) {
        List<Hecho> hechosFuente = fuente.getHechos();

        // Si alguna fuente NO tiene el hecho, no es mayoría absoluta
        if (!hechosFuente.contains(hecho)) {
          apareceEnTodas = false;
          break;
        }
      }

      if (apareceEnTodas) {
        hechosCurados.add(hecho);
      }
    }

    return hechosCurados;
  }
}
