package ar.edu.utn.frba.dds.dtos.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SolicitudEliminacionDTO {
    private Long id;
    private Long idHecho;
    private String fundamento;
    private String estadoSolicitud;
    private LocalDate fechaDeCreacion;

    public Long getIdHecho() {
        return idHecho;
    }

    public void setIdHecho(Long idHecho) {
        this.idHecho = idHecho;
    }

    public String getFundamento() {
        return fundamento;
    }

    public void setFundamento(String fundamento) {
        this.fundamento = fundamento;
    }
}
