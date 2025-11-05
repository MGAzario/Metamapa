package ar.edu.utn.frba.dds.models.entity.criterios;

import ar.edu.utn.frba.dds.models.entity.Hecho;
import java.util.List;

import ar.edu.utn.frba.dds.models.entity.criterios.ColeccionCriterio;
import ar.edu.utn.frba.dds.models.entity.criterios.OperadorLogico;
import org.springframework.stereotype.Component;

@Component
public class CriteriosApplier {
  public boolean cumple(List<ColeccionCriterio> criterios, Hecho h) {
    if (criterios == null || criterios.isEmpty()) return true;

    boolean acc = criterios.get(0).matches(h);

    for (int i = 1; i < criterios.size(); i++) {
      ColeccionCriterio c = criterios.get(i);
      boolean ok = c.matches(h);
      OperadorLogico op = (c.getOperador() != null) ? c.getOperador() : OperadorLogico.AND;

      if (op == OperadorLogico.OR) {
        acc = acc || ok;
      } else {
        acc = acc && ok;
      }
    }
    return acc;
  }
}
