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
    @Bean
    public CommandLineRunner inicializarYTestear(
            ICategoriaRepository categoriaRepository,
            FuentesConfig fuentesConfig, // Inyectamos FuentesConfig
            ServicioConfig servicioConfig) { // Inyectamos ServicioConfig

        return args -> {
            // --- SECCIÓN 1: PRUEBA DEL MAPA (FUENTES) ---
            System.out.println("==========================================");
            System.out.println("===== VERIFICACIÓN DE CONFIGURACIÓN DE FUENTES =====");

            // Acceso directo a la propiedad 'estatica'
            FuenteInfo estatica = fuentesConfig.getEstatica();

            if (estatica != null) {
                System.out.printf("Nombre: estatica, URL: %s, Tipo: %s%n",
                        estatica.getUrl(), estatica.getTipo());
            } else {
                System.err.println("❌ Fuente 'estatica' no fue cargada.");
            }

            // Si tienes más fuentes, debes acceder a cada una:
            FuenteInfo dinamica = fuentesConfig.getDinamica();
            if (dinamica != null) {
                System.out.printf("Nombre: dinamica, URL: %s, Tipo: %s%n",
                        dinamica.getUrl(), dinamica.getTipo());
            }

            // --- SECCIÓN 2: PRUEBA DEL VALOR SIMPLE (SERVICIO) ---
            System.out.println("==========================================");
            System.out.println("✅ VERIFICACIÓN DE VALOR SIMPLE:");
            System.out.println("Nombre del Servicio: " + servicioConfig.getNombreAgregador());
            System.out.println("Versión: " + servicioConfig.getVersion());
            System.out.println("==========================================");

            // --- SECCIÓN 3: LÓGICA EXISTENTE ---
            String nombreCategoria = "General";
            Categoria existe = categoriaRepository.findByNombre(nombreCategoria);
            if (existe == null) {
                Categoria categoria = new Categoria(nombreCategoria);
                categoriaRepository.save(categoria);
                System.out.println("✅ Categoría creada: " + nombreCategoria);
            } else {
                System.out.println("ℹ️ La categoría '" + nombreCategoria + "' ya existe, no se creó otra.");
            }
        };
    }

}
