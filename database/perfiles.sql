USE martini_usuarios;

ALTER TABLE perfiles_usuarios
    ADD COLUMN rut_empresa VARCHAR(30) NULL,
    ADD COLUMN tamano_empresa VARCHAR(80) NULL,
    ADD COLUMN declara_empresa BIT(1) NULL;