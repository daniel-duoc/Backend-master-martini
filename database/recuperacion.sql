USE martini_auth;

CREATE TABLE IF NOT EXISTS codigos_recuperacion (
                                                    usuario_id BIGINT NOT NULL,
                                                    codigo_hash VARCHAR(64) NOT NULL,
    expira_en BIGINT NOT NULL,

    PRIMARY KEY (usuario_id),

    CONSTRAINT fk_recuperacion_usuario
    FOREIGN KEY (usuario_id)
    REFERENCES credenciales(id)
    ON DELETE CASCADE
    );