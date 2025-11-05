package ar.edu.utn.frba.dds.models.entities.coleccionesYHechos;

import jakarta.persistence.*;
import lombok.Data;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
public class Hecho {
  private Categoria categoria;
  private String provincia;
  private LocalDateTime fechaDelHecho;

}
