package cl.mastermartini.recetas.model;

import jakarta.persistence.*;

@Entity
@Table(name = "videos")
public class Video {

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

    @Column(name = "youtube_id", length = 50)
    private String youtubeId;

    @Column(name = "busqueda_video", length = 255)
    private String busquedaVideo;

    public Video() {
    }

    public Video(
            String id,
            String titulo,
            Categoria categoria,
            NivelDificultad nivel,
            String youtubeId,
            String busquedaVideo
    ) {
        this.id = id;
        this.titulo = titulo;
        this.categoria = categoria;
        this.nivel = nivel;
        this.youtubeId = youtubeId;
        this.busquedaVideo = busquedaVideo;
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

    public String getYoutubeId() {
        return youtubeId;
    }

    public void setYoutubeId(String youtubeId) {
        this.youtubeId = youtubeId;
    }

    public String getBusquedaVideo() {
        return busquedaVideo;
    }

    public void setBusquedaVideo(String busquedaVideo) {
        this.busquedaVideo = busquedaVideo;
    }
}