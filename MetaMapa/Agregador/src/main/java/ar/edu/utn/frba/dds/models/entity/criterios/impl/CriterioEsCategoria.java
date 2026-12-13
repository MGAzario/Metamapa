package ar.edu.utn.frba.dds.models.entity.criterios.impl;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.models.entity.criterios.ColeccionCriterio;
import ar.edu.utn.frba.dds.models.entity.Categoria;
import ar.edu.utn.frba.dds.models.entity.Hecho;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Entity
@DiscriminatorValue("CATEGORIA_IDS")

@Slf4j
public class CriterioEsCategoria extends ColeccionCriterio {
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "categoria_id")
  private Categoria categoria;

  @Override public boolean matches(Hecho h) {
      log.debug("Categoria: " + categoria);
      log.debug("Hecho: " + h.getCategoria());
    var cats = h.getCategoria();
    return cats.equals(this.categoria);
  }
}