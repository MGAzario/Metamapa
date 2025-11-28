package ar.edu.utn.frba.dds.services.impl;

import ar.edu.utn.frba.dds.dtos.inputs.StatsInputDTO;
import ar.edu.utn.frba.dds.dtos.outputs.StatsOutputDTO;
import ar.edu.utn.frba.dds.models.entities.exporterCSV.IExportAdapter;
import ar.edu.utn.frba.dds.models.entities.stats.FilterStorage;
import ar.edu.utn.frba.dds.models.entities.stats.IStat;
import ar.edu.utn.frba.dds.models.entities.stats.StatBase;
import ar.edu.utn.frba.dds.models.repositories.IStatsRepository;
import ar.edu.utn.frba.dds.services.IStatsService;
import com.opencsv.CSVWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.logging.Filter;

@Service
public class StatsService implements IStatsService {

    @Autowired
    private final List<StatBase> estadisticas;

    @Autowired
    FilterStorage filterStorage;

    @Autowired
    private IStatsRepository statsRepository;

    @Autowired
    private RestTemplateBuilder restTemplateBuilder;

    public StatsService(List<StatBase> estadisticas) {
        this.estadisticas = estadisticas;
    }

    @Override
    public void updateStats() {
        RestTemplate restTemplate = new RestTemplate();
        StatsInputDTO statsInputDTO = restTemplate.getForObject("http://agregador-back.up.railway.app:8080/stats/", StatsInputDTO.class);
        for (StatBase stat : estadisticas) {
            stat.calculateStats(statsInputDTO, filterStorage.getFilter());
            statsRepository.save(stat);
        }
    }
    //METODO DE PRUEBA
    public void pruebaStats(StatsInputDTO statsInputDTO) {
        for (StatBase stat : estadisticas) {
            stat.calculateStats(statsInputDTO, filterStorage.getFilter());
            statsRepository.save(stat);
        }
    }


    @Override
    public byte[] generateUnifiedReport() throws IOException {
        StringWriter sw = new StringWriter();
        CSVWriter writer = new CSVWriter(sw);

        writer.writeNext(new String[]{"Estadistica", "Resultado", "Filtro", "FechaDeCalculo"});

        List<StatBase> stats = statsRepository.findAll();

        List<String[]> rows = new ArrayList<>();
        for (IStat stat : stats) {
            rows.add(new String[]{
                    stat.getNombre(),
                    stat.getValue(),
                    stat.getFiltro() != null ? stat.getFiltro() : "",
                    stat.getFechaEstadistica() != null ? stat.getFechaEstadistica().toString() : ""
            });
        }

        writer.writeAll(rows);
        writer.close();

        return sw.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public Set<StatsOutputDTO> getStats() {
        return Set.of();
    }

    @Override
    public void exportCSV() {

    }

}
