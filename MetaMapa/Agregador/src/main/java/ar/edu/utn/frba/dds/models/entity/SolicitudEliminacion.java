package ar.edu.utn.frba.dds.models.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "solicitud_eliminacion",
        indexes = {
                @Index(name="idx_sol_estado", columnList="estado_solicitud"),
                @Index(name="idx_sol_hecho",  columnList="hecho_id")
        })
public class SolicitudEliminacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hecho_id", nullable = false)
    private Hecho hecho;

    @Column(name = "fundamento", length = 4000)
    private String fundamento;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_solicitud", nullable = false, length = 16)
    private EstadoSolicitud estadoSolicitud;

    @Column(name = "fecha_creacion")
    private LocalDate fechaDeCreacion;
    // TODO: EXTRAER EL USUARIO DE LA SESION Y PONERSELO
    /*
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="decidido_por_id")
    private Usuario decididoPor;
*/

    public SolicitudEliminacion(Hecho hecho, String fundamento) {
        this.hecho = hecho;
        this.fundamento = fundamento;
        this.estadoSolicitud = EstadoSolicitud.PENDIENTE;
        this.fechaDeCreacion = LocalDate.now();
    }
    public void aceptada(){
        this.estadoSolicitud = EstadoSolicitud.APROBADA;
        hecho.darDeBaja();
    }
    public void rechazada(){
        this.estadoSolicitud = EstadoSolicitud.RECHAZADA;
    }

    @PrePersist
    protected void onCreate() {
        if (fechaDeCreacion == null) fechaDeCreacion = LocalDate.now();
        if (estadoSolicitud == null) estadoSolicitud = EstadoSolicitud.PENDIENTE;
    }
}
