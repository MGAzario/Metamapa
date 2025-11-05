package ar.edu.utn.frba.dds.models.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fuente")
@Data
public class Fuente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "fuente")
    private String nombre;

    @ManyToMany
    @JoinTable(
            name = "fuente_hecho",
            joinColumns = @JoinColumn(name = "id_fuente"),
            inverseJoinColumns = @JoinColumn(name = "id_hecho")
    )
    private List<Hecho> hechos = new ArrayList<>();

    public void addHecho(Hecho hecho){
        hechos.add(hecho);
    }
}
