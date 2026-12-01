
package cl.mastermartini.auth.model;

import jakarta.persistence.*;

@Entity
@Table(name = "codigos_recuperacion")
public class CodigoRecuperacion {

    @Id
    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "codigo_hash", nullable = false, length = 64)
    private String codigoHash;

    @Column(name = "expira_en", nullable = false)
    private long expiraEn;

    protected CodigoRecuperacion() {
    }

    public CodigoRecuperacion(
            Long usuarioId,
            String codigoHash,
            long expiraEn
    ) {
        this.usuarioId = usuarioId;
        renovar(codigoHash, expiraEn);
    }

    public void renovar(String codigoHash, long expiraEn) {
        this.codigoHash = codigoHash;
        this.expiraEn = expiraEn;
    }

    public String getCodigoHash() {
        return codigoHash;
    }

    public long getExpiraEn() {
        return expiraEn;
    }
}
