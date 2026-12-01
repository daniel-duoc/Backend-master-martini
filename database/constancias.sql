USE martini_cursos;

CREATE TABLE IF NOT EXISTS constancias (
                                           id VARCHAR(350) NOT NULL,
    usuario_id BIGINT NOT NULL,
    curso_id VARCHAR(255) NOT NULL,
    nombre VARCHAR(255) NOT NULL,
    fecha_emision BIGINT NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT uk_constancia_usuario_curso
    UNIQUE (usuario_id, curso_id)
    );