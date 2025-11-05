package ar.edu.utn.frba.dds.models.entity.consenso.impl;


import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.entity.consenso.IConsenso;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import java.util.ArrayList;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
@Getter
@Component("mayoriaSimpleStrategy")
public class CMayoriaSimpleStrategy implements IConsenso {
  private IFuenteRepository fuenteRepository;
  private final String nombre = "Mayoria Simple";

  @Autowired
  public CMayoriaSimpleStrategy(IFuenteRepository fuenteRepository) {
    this.fuenteRepository = fuenteRepository;
  }

  @Override
  public List<Hecho> aplicar(List<Hecho> hechosColeccion) {

    List<Fuente> fuentes = fuenteRepository.findAll();
    List<Hecho> hechosCurados = new ArrayList<>();

    for (Hecho hecho : hechosColeccion) {
      int cantidadFuentesQueContienen = 0;

      for (Fuente fuente : fuentes) {
        List<Hecho> hechosFuente = fuente.getHechos();

        // Filtramos hechos con el mismo título y atributos iguales
        boolean contiene = hechosFuente.stream()
            .anyMatch(h -> h.equals(hecho)); // ajustar equals según atributos relevantes

        if (contiene) {
          cantidadFuentesQueContienen++;
        }
      }

      // consensuado
      if (cantidadFuentesQueContienen >= Math.ceil(fuentes.size() / 2.0)) {
        hechosCurados.add(hecho);
      }
    }

    return hechosCurados;
  }
}
