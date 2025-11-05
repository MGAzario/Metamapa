package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.dtos.outputs.StatsOutputDTO;

import java.io.IOException;
import java.util.Set;

public interface IStatsService {
    void updateStats();
    byte[] generateUnifiedReport() throws IOException;
    Set<StatsOutputDTO> getStats();
    void exportCSV();
}
