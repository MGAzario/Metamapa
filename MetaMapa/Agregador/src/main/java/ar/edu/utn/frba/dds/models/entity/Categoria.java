package ar.edu.utn.frba.dds.models.entity;

import jakarta.persistence.*;

import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "categoria",
        indexes = @Index(name="idx_categoria_nombre", columnList="nombre", unique=true))
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false,unique=true, length = 255)
    String nombre;

    @OneToMany(mappedBy = "categoria",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private Set<Hecho> hechos;

    public Categoria(String nombre) {
        this.nombre = nombre;
    }
}
