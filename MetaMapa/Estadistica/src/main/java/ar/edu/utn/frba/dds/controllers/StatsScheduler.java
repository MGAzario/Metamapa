package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.dtos.outputs.StatsOutputDTO;
import ar.edu.utn.frba.dds.services.IStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class StatsScheduler {
    @Autowired
    private IStatsService statsService;

    @Scheduled(cron = "0 0 12 * * ?")
    public void StatsRefresh() {
        statsService.updateStats();
    }
}
