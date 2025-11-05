package ar.edu.utn.frba.dds.models.entities;

import jakarta.persistence.*;
import lombok.Data;


import java.util.Set;

@Data
@Entity
@Table(name = "categoria")
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre")
    private String nombre;

    @OneToMany(mappedBy = "categoria")
    private Set<Hecho> hechos;
}
