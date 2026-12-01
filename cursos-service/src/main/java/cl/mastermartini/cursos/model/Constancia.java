
package cl.mastermartini.cursos.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "constancias",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"usuario_id", "curso_id"}
        )
)
public class Constancia {

    @Id
    @Column(length = 350)
    private String id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "curso_id", nullable = false, length = 255)
    private String cursoId;

    @Column(nullable = false, length = 255)
    private String nombre;

    @Column(name = "fecha_emision", nullable = false)
    private long fechaEmision;

    protected Constancia() {
    }

    public Constancia(
            Long usuarioId,
            String cursoId,
            String nombre
    ) {
        this.id = usuarioId + ":" + cursoId;
        this.usuarioId = usuarioId;
        this.cursoId = cursoId;
        this.nombre = nombre;
        this.fechaEmision = System.currentTimeMillis();
    }

    public String getId() {
        return id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getCursoId() {
        return cursoId;
    }

    public String getNombre() {
        return nombre;
    }

    public long getFechaEmision() {
        return fechaEmision;
    }
}
