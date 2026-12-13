package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.models.entities.exporterCSV.impl.ExportCSV;
import ar.edu.utn.frba.dds.models.entities.exporterCSV.impl.ExportCSVAdapter;
import ar.edu.utn.frba.dds.models.entities.stats.IStat;
import ar.edu.utn.frba.dds.models.entities.stats.impl.ProvinciaConMasHechos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
public class TestCSV {

    @Autowired
    private ExportCSVAdapter exportCSVAdapter; // Spring inyecta el bean

    @Test
    @DisplayName("Generar CSV")
    public void testCSV() throws Exception {

        String url = "csvPrueba";
        List<IStat> data = new ArrayList<>();

        ProvinciaConMasHechos p1 = new ProvinciaConMasHechos();
        p1.setValue("Buenos Aires");
        ProvinciaConMasHechos p2 = new ProvinciaConMasHechos();
        p2.setValue("Buenos Aires");
        ProvinciaConMasHechos p3 = new ProvinciaConMasHechos();
        p3.setValue("Entre Rios");
        ProvinciaConMasHechos p4 = new ProvinciaConMasHechos();
        p4.setValue("Buenos Aires");

        data.add(p1);
        data.add(p2);
        data.add(p3);
        data.add(p4);

        exportCSVAdapter.export(url, data);
    }
}
