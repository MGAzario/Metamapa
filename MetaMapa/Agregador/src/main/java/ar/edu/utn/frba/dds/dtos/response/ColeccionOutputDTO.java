package ar.edu.utn.frba.dds.dtos.response;

import ar.edu.utn.frba.dds.models.entity.consenso.AlgoConsenso;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class ColeccionOutputDTO {
    private String handle;
    private String titulo;
    private String descripcion;
    private String algoritmoConsenso;
    //private Set<TipoFuente> tiposFuente;
}

