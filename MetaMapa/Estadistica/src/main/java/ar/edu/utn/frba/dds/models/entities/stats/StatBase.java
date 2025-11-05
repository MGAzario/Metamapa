package ar.edu.utn.frba.dds.models.entities.stats;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "stats")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_estadistica")
public abstract class StatBase implements IStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "value")
    private String value;

    @Column(name = "filtro")
    private String filtro;

    @Column(name = "fecha_estadistica")
    private LocalDate fechaEstadistica;


}
