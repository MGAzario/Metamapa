package ar.edu.utn.frba.dds.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "diccionario_normalizacion")
public class Diccionario {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(name = "tipo", nullable = false)
  private String tipo;        //ubicacion/categoria/hecho
  @Column(name = "variante", nullable = false)
  private String variante;
  @Column(name = "valor_normalizado", nullable = false)
  private String valorNormalizado;

  public Diccionario(String tipo, String variante, String valorNormalizado) {
    this.tipo = tipo;
    this.variante = variante;
    this.valorNormalizado = valorNormalizado;
  }
}

