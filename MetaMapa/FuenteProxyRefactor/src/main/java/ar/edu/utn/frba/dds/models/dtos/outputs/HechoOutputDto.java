package ar.edu.utn.frba.dds.models.dtos.outputs;
import ar.edu.utn.frba.dds.models.impl.Categoria;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Getter
@Setter
public class HechoOutputDto {

    private Long id;
    private String titulo;
    private String descripcion;
    private Set<Categoria> categorias;
    private Double latitud;
    private Double longitud;
    private LocalDate fechaDelHecho;
    private LocalDateTime fechaCreacion;
  }

