package ar.edu.utn.frba.dds.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;


@Getter
@Setter

@Entity
@Table(name = "hecho")
public class Hecho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "titulo",nullable = false)
    private String titulo;

    @Column(name = "descripcion", nullable = false, length = 1000)
    private String descripcion;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "categoria_id",referencedColumnName = "id", nullable = false)
    private Categoria categoria;

    @Column(name = "latitud")
    private Double latitud;

    @Column(name = "longitud")
    private Double longitud;


    @Column(name = "fecha")
    private LocalDate fechaDelHecho;

    @Column(name = "fecha_creacion")
    private LocalDate fechaCreacion;

    @Column (name = "modificado_o_nuevo")
    private Boolean modificado = true;

    public Hecho() {
        this.fechaCreacion = LocalDate.now();
    }
    public void setFechaCreacion(){
        this.fechaCreacion = LocalDate.now();
    }
    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
