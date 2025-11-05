package ar.edu.utn.frba.dds.config;

public class FuenteInfo { // <-- ¡Ya no es static class!
    private String url;
    private String tipo; // ESTATICA, DINAMICA, PROXY

    // Getters
    public String getUrl() { return url; }
    public String getTipo() { return tipo; }

    // Setters (requeridos para el binding de Spring)
    public void setUrl(String url) { this.url = url; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    @Override
    public String toString() {
        return "FuenteInfo{url='" + url + "', tipo='" + tipo + "'}";
    }
}