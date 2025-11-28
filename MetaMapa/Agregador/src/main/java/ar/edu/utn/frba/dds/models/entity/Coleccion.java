package ar.edu.utn.frba.dds.models.entity;

import ar.edu.utn.frba.dds.models.entity.criterios.ColeccionCriterio;

import ar.edu.utn.frba.dds.models.entity.consenso.AlgoConsenso;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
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
@Table(name = "coleccion")
public class Coleccion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique=true,nullable = false)
    private String handle;
    @Column(name = "titulo", nullable = false)
    private String titulo;
    @Column (name = "descripcion", nullable = false)
    private String descripcion;

    //TODO: EXTRAER EL USUARIO DE LA SESION Y AGREGARSELO
    @Column(name = "usuario")
    private String creadoPor;

    @OneToMany(mappedBy = "coleccion",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private Set<ColeccionCriterio> criterios = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "consenso_algo", length = 32)
    private AlgoConsenso algoritmoConsenso;

    @ManyToMany
    @JoinTable(
        name = "coleccion_fuente",
        joinColumns = @JoinColumn(name = "coleccion_id"),
        inverseJoinColumns = @JoinColumn(name = "fuente_id")
    )
    private List<Fuente> fuentes = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "coleccion_hecho",
            joinColumns = @JoinColumn(name = "coleccion_id"),
            inverseJoinColumns = @JoinColumn(name = "hecho_id")
    )
    private List<Hecho> hechosColeccion = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "coleccion_consensuados",
        joinColumns = @JoinColumn(name = "coleccion_id"),
        inverseJoinColumns = @JoinColumn(name = "hecho_id")
    )
    private List<Hecho> hechosCurados = new ArrayList<>();

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn = LocalDateTime.now();

    @Column(name = "actualizada_en", nullable = false)
    private LocalDateTime actualizadaEn = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        this.creadaEn = LocalDateTime.now();
        this.actualizadaEn = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.actualizadaEn = LocalDateTime.now();
    }

    public void addFuente(Fuente fuente) {
        this.fuentes.add(fuente);
    }

    public void addCriterio(ColeccionCriterio criterio){this.criterios.add(criterio);}

    public void agregarHechosQueCumplen(List<Hecho> hechos){

        for (Hecho hecho : hechos) {
            System.out.println("Verificando si cumple");
            boolean cumpleTodos = this.criterios.stream()
                    .allMatch(criterio -> criterio.matches(hecho));

            if (cumpleTodos) {
                this.hechosColeccion.add(hecho);
            }
        }
    }

    public void recalcularHechosQueCumplen(){
        for (Hecho hecho : this.hechosColeccion) {
            boolean cumpleTodos = this.criterios.stream()
                    .allMatch(criterio -> criterio.matches(hecho));

            if (!cumpleTodos) {
                this.hechosColeccion.remove(hecho);
            }
        }
    }
}

