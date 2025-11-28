package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.config.FuenteInfo;
import ar.edu.utn.frba.dds.config.FuentesConfig;
import ar.edu.utn.frba.dds.config.ServicioConfig;
import ar.edu.utn.frba.dds.models.entity.Categoria;
import ar.edu.utn.frba.dds.models.repositories.ICategoriaRepository;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

import java.util.Map;


@EnableScheduling
@SpringBootApplication
@EnableConfigurationProperties({FuentesConfig.class, ServicioConfig.class})
public class AppAgregador
{
    public static void main(String[] args) {
        SpringApplication.run(AppAgregador.class, args);
    }
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

}
