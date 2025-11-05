package ar.edu.utn.frba.dds.schedulers;

import ar.edu.utn.frba.dds.services.IHechosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class HechosScheduler {

    IHechosService hechosService;

    public HechosScheduler(IHechosService hechosService) {
        this.hechosService = hechosService;
    }

    @Scheduled(cron = "0 0 * * * *") // Ejecuta cada una hora
    public void actualizarFuentes() {
        hechosService.actualizarFuentes();
    }
}
