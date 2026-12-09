CREATE TABLE IF NOT EXISTS usuario (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    usuario VARCHAR(50) UNIQUE NOT NULL,
    senha VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS genero (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS livro (
    id SERIAL PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    autor VARCHAR(150) NOT NULL,
    ano INTEGER NOT NULL,
    lido BOOLEAN NOT NULL DEFAULT FALSE,
    resumo TEXT,
    nota INTEGER,
    capa_url VARCHAR(255),
    usuario_id INTEGER NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    genero_id INTEGER NOT NULL REFERENCES genero(id) ON DELETE CASCADE
);

INSERT INTO genero (nome)
SELECT iniciais.nome
FROM (VALUES ('Ficção Científica'), ('Romance'), ('Fantasia'),
             ('Suspense / Mistério'), ('Biografia'), ('Não-Ficção')) AS iniciais(nome)
WHERE NOT EXISTS (
    SELECT 1 FROM genero g
    WHERE lower(g.nome COLLATE "und-x-icu") = lower(iniciais.nome COLLATE "und-x-icu")
);

ALTER TABLE livro ALTER COLUMN nota DROP NOT NULL;
ALTER TABLE livro ALTER COLUMN nota DROP DEFAULT;
