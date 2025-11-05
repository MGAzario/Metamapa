package ar.edu.utn.frba.dds.dtos;

import java.time.LocalDate;
import lombok.Data;

@Data
public class DiccionarioOutputDTO {
  private String tipo;
  private String variante;
  private String valorNormalizado;

  private String categoriaNormalizada;
  private String ciudadNormalizada;
  private String provinciaNormalizada;
  private LocalDate fechaNormalizada;
}
