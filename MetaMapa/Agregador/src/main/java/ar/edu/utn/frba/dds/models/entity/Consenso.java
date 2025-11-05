package ar.edu.utn.frba.dds.models.entity;

import ar.edu.utn.frba.dds.models.entity.consenso.AlgoConsenso;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name = "consenso",
    indexes = {
        @Index(name="idx_consenso_coleccion_externa", columnList="coleccion_id, externa_id"),
        @Index(name="idx_consenso_fecha", columnList="created_at")
    })
public class Consenso {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "coleccion_id", nullable = false)
  private Coleccion coleccion;

  @Column(name = "externa_id", nullable = false, length = 191)
  private String externaId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "hecho_elegido_id", nullable = false)
  private Hecho hechoElegido;

  @Column(name = "algoritmo", nullable = false, length = 64)
  private AlgoConsenso algoritmo;


  @Column(name = "detalle", columnDefinition = "TEXT")
  private String detalle;

  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt = LocalDateTime.now();
}
