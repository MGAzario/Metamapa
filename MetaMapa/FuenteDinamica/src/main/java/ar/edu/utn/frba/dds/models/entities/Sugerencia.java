package ar.edu.utn.frba.dds.models.entities;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sugerencia")
public class Sugerencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "texto")
    private String texto;
    @Column(name = "fecha")
    private LocalDateTime fecha;

    @ManyToOne
    @JoinColumn(name = "id_administrador",nullable = false)
    private Administrador autor;

    @OneToOne
    @JoinColumn(name = "id_hecho", nullable = false, unique = true)
    private Hecho hecho;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoSugerencia estado;

    public Sugerencia(Long idSugerencia, String texto, LocalDateTime fecha, Administrador autor) {
      this.id= idSugerencia;
      this.texto = texto;
      this.fecha = fecha;
      this.autor = autor;
    }
}
