package ar.edu.utn.frba.dds.models.entity.criterios.impl;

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

public class CriterioEsCategoria extends ColeccionCriterio {
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "categoria_id")
  private Categoria categoria;

  @Override public boolean matches(Hecho h) {
      System.out.println("Categoria: " + categoria);
      System.out.println("Hecho: " + h.getCategoria());
    var cats = h.getCategoria();
    return cats.equals(this.categoria);
  }
}