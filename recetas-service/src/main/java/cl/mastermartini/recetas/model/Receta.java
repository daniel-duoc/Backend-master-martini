package cl.mastermartini.recetas.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recetas")
public class Receta {

    @Id
    @Column(length = 100)
    private String id;

    @Column(nullable = false, length = 255)
    private String titulo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NivelDificultad nivel;

    @Column(name = "imagen_url", length = 2048)
    private String imagenUrl;

    @Column(name = "consulta_imagen", length = 255)
    private String consultaImagen;

    @OneToMany(
            mappedBy = "receta",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("orden ASC")
    private List<Ingrediente> ingredientes = new ArrayList<>();

    @OneToMany(
            mappedBy = "receta",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("orden ASC")
    private List<PasoPreparacion> pasos = new ArrayList<>();

    public Receta() {
    }

    public Receta(
            String id,
            String titulo,
            Categoria categoria,
            NivelDificultad nivel,
            String imagenUrl,
            String consultaImagen
    ) {
        this.id = id;
        this.titulo = titulo;
        this.categoria = categoria;
        this.nivel = nivel;
        this.imagenUrl = imagenUrl;
        this.consultaImagen = consultaImagen;
    }

    public void agregarIngrediente(Ingrediente ingrediente) {
        ingredientes.add(ingrediente);
        ingrediente.setReceta(this);
    }

    public void agregarPaso(PasoPreparacion paso) {
        pasos.add(paso);
        paso.setReceta(this);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public NivelDificultad getNivel() {
        return nivel;
    }

    public void setNivel(NivelDificultad nivel) {
        this.nivel = nivel;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public String getConsultaImagen() {
        return consultaImagen;
    }

    public void setConsultaImagen(String consultaImagen) {
        this.consultaImagen = consultaImagen;
    }

    public List<Ingrediente> getIngredientes() {
        return ingredientes;
    }

    public List<PasoPreparacion> getPasos() {
        return pasos;
    }
}
