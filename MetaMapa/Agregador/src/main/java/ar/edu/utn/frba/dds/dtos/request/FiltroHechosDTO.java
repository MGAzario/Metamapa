package ar.edu.utn.frba.dds.dtos.request;


import ar.edu.utn.frba.dds.models.entity.criterios.OperadorLogico;
import ar.edu.utn.frba.dds.models.entity.criterios.TipoCriterio;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class FiltroHechosDTO {

        private TipoCriterio tipo;        // POR_FECHA | ES_CATEGORIA | UBICACION
        private OperadorLogico operador;  // AND | OR

        private LocalDate desde;
        private LocalDate hasta;
        private String categoriaNombre;
        private Double latMin,latMax,lonMin,lonMax;

}