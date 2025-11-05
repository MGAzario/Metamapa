package ar.edu.utn.frba.dds.models.entities.exporterCSV.impl;

import com.opencsv.CSVWriter;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Component
public class ExportCSV {

    public void exportCSV(Path path, List<String[]> data) throws Exception {
        try (CSVWriter writer = new CSVWriter(new FileWriter(path.toString()))) {
            writer.writeAll(data);
        }
    }
}
