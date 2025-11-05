package ar.edu.utn.frba.dds.config;


import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties(prefix = "fuentes")
public class FuentesConfig {

    // Las claves del YAML se inyectan directamente como objetos FuenteInfo
    private FuenteInfo estatica;
    private FuenteInfo dinamica;
    private FuenteInfo metamapa;
    private FuenteInfo catedra;

    // Getters y Setters para cada propiedad (requeridos para el binding)

    public FuenteInfo getEstatica() { return estatica; }
    public void setEstatica(FuenteInfo estatica) { this.estatica = estatica; }

    public FuenteInfo getDinamica() { return dinamica; }
    public void setDinamica(FuenteInfo dinamica) { this.dinamica = dinamica; }

    public FuenteInfo getMetamapa() { return metamapa; }
    public void setMetamapa(FuenteInfo metamapa) { this.metamapa = metamapa; }

    public FuenteInfo getCatedra() { return catedra; }
    public void setCatedra(FuenteInfo catedra) { this.catedra = catedra; }
}