package cl.mastermartini.recetas.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "pasos_preparacion",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_paso_receta_orden",
                columnNames = {"receta_id", "orden"}
        )
)
public class PasoPreparacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receta_id", nullable = false)
    private Receta receta;

    @Column(nullable = false)
    private Integer orden;

    @Column(nullable = false, length = 2000)
    private String descripcion;

    public PasoPreparacion() {
    }

    public PasoPreparacion(
            Integer orden,
            String descripcion
    ) {
        this.orden = orden;
        this.descripcion = descripcion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Receta getReceta() {
        return receta;
    }

    public void setReceta(Receta receta) {
        this.receta = receta;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}