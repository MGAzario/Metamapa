package ar.edu.utn.frba.dds.models.entities;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvDate;
import java.util.List;

import jakarta.persistence.*;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "hecho")
public class Hecho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Column(name = "descripcion")
    private String descripcion;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Embedded
    private Coordenada coordenada;

    @Column(name = "ubicacion")
    private String ubicacion;

    @CsvDate("dd/MM/yyyy")
    @Column(name = "fecha")
    private LocalDate fechaDelHecho;

    @Column(name = "fecha_creación")
    private LocalDate fechaCreacion;

    @Column(name = "es_anonimo")
    private Boolean esAnonimo=false;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "contribuyente_id")
    private Contribuyente contribuyente;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_revision")
    private EstadoRevisionHecho estadoRevision = EstadoRevisionHecho.PENDIENTE;

    @OneToOne(mappedBy = "hecho", cascade = CascadeType.ALL, orphanRemoval = true)
    private Sugerencia sugerencia;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_contenido")
    private Contenido tipoContenido;

    @Column(name = "imagenUrl")
    private String imagenUrl;

    @ManyToMany
    @JoinTable(name = "hecho_etiqueta", joinColumns = @JoinColumn(name = "hecho_id"), inverseJoinColumns = @JoinColumn(name = "etiqueta_id"))
    private Set<Etiqueta> etiqueta;

    public void setTipoContenido(Contenido tipoContenido) {
        this.tipoContenido = tipoContenido;
    }

    public Contenido getTipoContenido() {
        return this.tipoContenido;
    }

    public Long getId(){ return this.id; }
    public void setId(Long id){this.id = id;}
    public void setFechaCreacion(){this.fechaCreacion = LocalDate.now();}
    public boolean esEditable() { return !esAnonimo; }
    public void revisar(EstadoRevisionHecho nuevoEstado) {
        this.estadoRevision = nuevoEstado;
    }


    public void agregarSugerencia(Sugerencia sugerencia) {
        if (sugerencia == null) {
            throw new IllegalArgumentException("La sugerencia no puede ser null");
        }

        this.sugerencia = sugerencia;
        sugerencia.setHecho(this);

        if (this.estadoRevision == EstadoRevisionHecho.PENDIENTE) {
            this.estadoRevision = EstadoRevisionHecho.ACEPTADO_CON_SUGERENCIA;
        }
    }

}
