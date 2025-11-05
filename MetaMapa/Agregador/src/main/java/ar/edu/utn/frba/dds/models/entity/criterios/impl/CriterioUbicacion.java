package ar.edu.utn.frba.dds.models.entity.criterios.impl;

import ar.edu.utn.frba.dds.models.entity.criterios.ColeccionCriterio;
import ar.edu.utn.frba.dds.models.entity.Hecho;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@DiscriminatorValue("UBICACIONES")
public class CriterioUbicacion extends ColeccionCriterio {

  private Double latMin, latMax, lonMin, lonMax;

  @Override
  public boolean matches(Hecho h) {
    var c = h.getCoordenada();
    if (c == null || c.getLatitud() == null || c.getLongitud() == null) return false;
    double lat = c.getLatitud(), lon = c.getLongitud();
    if (latMin != null && lat <  latMin) return false;
    if (latMax != null && lat >  latMax) return false;
    if (lonMin != null && lon <  lonMin) return false;
    if (lonMax != null && lon >  lonMax) return false;
    return true;
  }
}
