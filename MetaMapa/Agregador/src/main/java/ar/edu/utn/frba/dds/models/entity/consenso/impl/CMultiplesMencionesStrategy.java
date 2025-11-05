package ar.edu.utn.frba.dds.models.entity.consenso.impl;


import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.entity.consenso.IConsenso;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Getter
@Component("multiplesMenciones")
public class CMultiplesMencionesStrategy implements IConsenso {
  private IFuenteRepository fuenteRepository;
  String nombre = "MultiplesMenciones";

  @Autowired
  public CMultiplesMencionesStrategy(IFuenteRepository fuenteRepository) {
    this.fuenteRepository = fuenteRepository;
  }

  @Override
  public List<Hecho> aplicar(List<Hecho> hechosColeccion) {
    List<Fuente> fuentes = fuenteRepository.findAll();
    List<Hecho> hechosCurados = new ArrayList<>();

    for (Hecho hecho : hechosColeccion) {
      int cantidadFuentesQueContienen = 0;
      boolean hayConflictos = false;

      for (Fuente fuente : fuentes) {
        List<Hecho> hechosFuente = fuente.getHechos();

        List<Hecho> mismosTitulo = hechosFuente.stream()
            .filter(h -> h.getTitulo().equals(hecho.getTitulo()))
            .toList();

        if (!mismosTitulo.isEmpty()) {
          cantidadFuentesQueContienen++;

          for (Hecho h : mismosTitulo) {
            if (!h.equals(hecho)) {
              hayConflictos = true;
              break;
            }
          }
        }

        if (hayConflictos) break;
      }

      // Si es consensuado
      if (cantidadFuentesQueContienen >= 2 && !hayConflictos) {
        hechosCurados.add(hecho);
      }
    }

    return hechosCurados;
  }
}