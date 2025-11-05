package ar.edu.utn.frba.dds.models.entity.criterios;

import ar.edu.utn.frba.dds.models.entity.Coleccion;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name="tipo", length=32)
public abstract class ColeccionCriterio {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "coleccion_id", nullable = false)
  private Coleccion coleccion;

  @Enumerated(EnumType.STRING)
  @Column(name = "operador", nullable = false,length=8)
  private OperadorLogico operador = OperadorLogico.AND; // AND | OR

  public abstract boolean matches(Hecho h);
}
