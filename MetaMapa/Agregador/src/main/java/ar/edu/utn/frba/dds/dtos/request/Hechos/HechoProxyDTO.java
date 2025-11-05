package ar.edu.utn.frba.dds.dtos.request.Hechos;

import ar.edu.utn.frba.dds.models.entity.Categoria;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Component
@Getter
public class HechoProxyDTO {

    private Long id;
    private String titulo;
    private String descripcion;
    private Set<Categoria> categorias;
    private Double latitud;
    private Double longitud;
    private LocalDate fechaDelHecho;
    private LocalDateTime fechaCreacion;
}
