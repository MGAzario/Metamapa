package ar.edu.utn.frba.dds.models.entities.stats;

import ar.edu.utn.frba.dds.dtos.inputs.StatsFilterDTO;
import ar.edu.utn.frba.dds.dtos.inputs.StatsInputDTO;
import ar.edu.utn.frba.dds.dtos.outputs.StatsOutputDTO;

import java.time.LocalDate;
import java.util.List;

public interface IStat {
    void calculateStats(StatsInputDTO statsInputDTO, StatsFilterDTO statsFilterDTO);

    String getNombre();
    String getValue();
    String getFiltro();
    LocalDate getFechaEstadistica();
}
