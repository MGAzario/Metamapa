package ar.edu.utn.frba.dds;

import lombok.extern.slf4j.Slf4j;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;




@Slf4j
@SpringBootApplication
public class AppEstatica {
    public static void main(String[] args) {
        SpringApplication.run(AppEstatica.class, args);
    }
    /*
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
    @Bean
    public CommandLineRunner initHechos(IImportadorService importador) {
        return args -> {
            URL resourceUrl = getClass().getClassLoader().getResource("desastres_naturales_argentina.csv");
            Path path = Paths.get(resourceUrl.toURI());

            importador.importar(Files.newInputStream(path));
            log.debug("🟢 Hechos Cargados");
        };
    }
*/
}
