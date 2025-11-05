package ar.edu.utn.frba.dds.models.entities.exporterCSV;

import ar.edu.utn.frba.dds.models.entities.stats.IStat;

import java.nio.file.Path;
import java.util.List;

public interface IExportAdapter {
    void export(String url, List<IStat> data);
}
