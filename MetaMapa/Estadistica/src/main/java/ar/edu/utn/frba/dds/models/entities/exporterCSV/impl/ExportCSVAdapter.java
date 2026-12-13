package ar.edu.utn.frba.dds.models.entities.exporterCSV.impl;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.models.entities.exporterCSV.IExportAdapter;
import ar.edu.utn.frba.dds.models.entities.stats.IStat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;


@Slf4j
@Component
public class ExportCSVAdapter implements IExportAdapter {

    @Autowired
    private ExportCSV exportCSV;

    @Override
    public void export(String url, List<IStat> data) {
        Path path = Paths.get(url + ".csv");

        List<String[]> csvData = new ArrayList<>();

        csvData.add(new String[] {"Stat", "Value"});

        for (IStat stat : data) {
            csvData.add(new String[] { stat.getNombre(), stat.getValue() });
        }

        try{exportCSV.exportCSV(path, csvData);}
        catch(Exception e){
            log.error(e.getMessage(), e);
        }
    }
}
