ALTER TABLE usuario ADD COLUMN permissao VARCHAR(20) NOT NULL DEFAULT 'LEITOR';
ALTER TABLE usuario ADD CONSTRAINT usuario_permissao_check CHECK (permissao IN ('LEITOR', 'ADMIN'));

ALTER TABLE livro DROP CONSTRAINT IF EXISTS livro_genero_id_fkey;
ALTER TABLE livro ADD CONSTRAINT livro_genero_id_fkey
    FOREIGN KEY (genero_id) REFERENCES genero(id) ON DELETE RESTRICT;

CREATE UNIQUE INDEX genero_nome_sem_distincao_de_maiusculas
    ON genero (lower(nome COLLATE "und-x-icu"));
CREATE INDEX livro_usuario_id_idx ON livro (usuario_id);
CREATE INDEX livro_genero_id_idx ON livro (genero_id);
