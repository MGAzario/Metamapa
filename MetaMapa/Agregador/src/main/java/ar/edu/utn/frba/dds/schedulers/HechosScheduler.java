package ar.edu.utn.frba.dds.schedulers;

import ar.edu.utn.frba.dds.services.IHechosService;
import ar.edu.utn.frba.dds.services.impl.AgregadorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class HechosScheduler {

    AgregadorService agregadorService;

    public HechosScheduler(AgregadorService agregadorService) {
        this.agregadorService = agregadorService;
    }

    @Scheduled(cron = "0 0 * * * *") // Ejecuta cada una hora
    public void actualizarFuentes() {
        agregadorService.sincronizarCatalogoDeFuentes();
        agregadorService.obtenerTodosLosHechos();
    }
}
