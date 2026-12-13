package ar.edu.utn.frba.dds.models.entity.criterios.impl;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.models.entity.criterios.ColeccionCriterio;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;


import java.time.LocalDate;
@Slf4j
@Getter
@Setter
@Entity
@DiscriminatorValue("FECHA_ENTRE")
public class CriterioFechaEntre extends ColeccionCriterio {
  private LocalDate desde, hasta;

  @Override public boolean matches(Hecho h) {
    var f = h.getFechaDelHecho();
      log.debug("Desde: " + desde);
      log.debug("Hasta: " + hasta);
      log.debug("Fecha del Hecho: " + h.getFechaDelHecho());
    if (f == null) return false;
    if (desde != null && f.isBefore(desde)) return false;
    if (hasta != null && f.isAfter(hasta)) return false;
    return true;
  }
}