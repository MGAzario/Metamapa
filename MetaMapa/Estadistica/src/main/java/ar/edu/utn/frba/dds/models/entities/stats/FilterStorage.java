package ar.edu.utn.frba.dds.models.entities.stats;

import ar.edu.utn.frba.dds.dtos.inputs.StatsFilterDTO;
import org.springframework.stereotype.Component;

@Component
public class FilterStorage {
    private StatsFilterDTO currentFilter;

    public void setFilter(StatsFilterDTO filter) {
        this.currentFilter = filter;
    }

    public StatsFilterDTO getFilter() {
        return currentFilter;
    }
}
