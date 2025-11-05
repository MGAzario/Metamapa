package ar.edu.utn.frba.dds.models.entity.consenso.impl;

import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Hecho;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import ar.edu.utn.frba.dds.models.entity.consenso.IConsenso;
import org.springframework.stereotype.Component;

@Component
public class ConsensoApplier {
  public List<Hecho> apply(IConsenso algo, Map<Fuente, List<Hecho>> porFuente) {
    if (algo == null || porFuente == null) return List.of();

    List<Hecho> todosLosHechos = new ArrayList<>();
    for (List<Hecho> hechosDeUnaFuente : porFuente.values()) {
      todosLosHechos.addAll(hechosDeUnaFuente);
    }

    return algo.aplicar(todosLosHechos);
  }
}