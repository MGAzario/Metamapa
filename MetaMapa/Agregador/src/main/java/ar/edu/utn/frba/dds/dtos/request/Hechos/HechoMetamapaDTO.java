package ar.edu.utn.frba.dds.dtos.request.Hechos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Set;

@Component
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
public class HechoMetamapaDTO {

    private Long id;
    private String titulo;
    private String descripcion;
    private Set<CategoriaDto> categorias;
    private Double latitud;
    private Double longitud;
    private LocalDate fechaDelHecho;
    private LocalDate fechaCreacion;
    private Boolean curado;
    private Boolean dadoDeBaja;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CategoriaDto {
        private Long id;
        private String nombre;

        // getters & setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
        }
    }

}