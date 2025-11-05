package ar.edu.utn.frba.dds.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "servicio")
public class ServicioConfig {

    private String nombreAgregador; // Mapea servicio.nombre-agregador
    private String version;

    // Getters y Setters son requeridos para el binding

    public String getNombreAgregador() { return nombreAgregador; }
    public void setNombreAgregador(String nombreAgregador) { this.nombreAgregador = nombreAgregador; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
}