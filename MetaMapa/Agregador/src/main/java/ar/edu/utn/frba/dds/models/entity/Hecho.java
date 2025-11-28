package ar.edu.utn.frba.dds.models.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "hecho")
public class Hecho {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "externa_id", length = 191)
  private String externaId;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "fuente_hecho",
            joinColumns = @JoinColumn(name = "id_hecho"),
            inverseJoinColumns = @JoinColumn(name = "id_fuente")
    )
  private List<Fuente> fuentes = new ArrayList<>();

  @Column(name = "titulo", length=255)
  private String titulo;

  @Lob
  private String descripcion;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "categoria_id")
  private Categoria categoria;

  @Column(name = "lugar")
  private String lugar;

    @Column(name = "imagenUrl")
    private String imagenUrl;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "latitud",  column = @Column(name = "latitud",  nullable = false)),
      @AttributeOverride(name = "longitud", column = @Column(name = "longitud", nullable = false))
  })
  private Coordenada coordenada;

  @Column(name = "fecha_del_hecho")
  private LocalDate fechaDelHecho;

  @Column(name = "fecha_creacion")
  private LocalDate fechaCreacion;

  @Transient
  private boolean cumpleCriterios;

  @Column(name = "dado_baja")
  private boolean dadoDeBaja = false;

  @Column(name="curado")
  private boolean curado = false;

  @Column(name = "usuario_id")
  private Long usuarioId;

  @ManyToMany(mappedBy = "hechosColeccion")
  public List<Coleccion> coleccion;

  @ManyToMany(mappedBy = "hechosCurados")
  public List<Coleccion> coleccionConsensuada;

  public Boolean isCurado(){
    return curado;
  }

  public void darDeBaja() { this.dadoDeBaja = true; }

  public boolean estaActivo() { return !dadoDeBaja; }

  @PrePersist
  protected void onCreate() {
    if (fechaCreacion == null) fechaCreacion = LocalDate.now();
  }

  public void agregarFuente(Fuente fuente) {
      fuentes.add(fuente);
  }
}
