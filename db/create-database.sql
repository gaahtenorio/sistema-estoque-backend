-- ==========================================================================
-- EstoqueUp — Criação do banco de dados (PostgreSQL)
-- Execute uma única vez, no pgAdmin ou no psql.
-- ==========================================================================

-- 1) Banco de dados
CREATE DATABASE estoque
    WITH ENCODING 'UTF8'
    TEMPLATE template0;

-- 2) (Opcional) usuário dedicado da aplicação
-- CREATE USER estoque_app WITH PASSWORD 'troque_esta_senha';
-- GRANT ALL PRIVILEGES ON DATABASE estoque TO estoque_app;

-- ==========================================================================
-- 3) Tabelas — referência da modelagem
--
-- ATENÇÃO: em desenvolvimento NÃO é preciso executar os CREATE TABLE abaixo.
-- O Hibernate cria/atualiza as tabelas automaticamente a partir das entidades
-- (spring.jpa.hibernate.ddl-auto=update) na primeira vez que a API sobe.
--
-- Este script serve para:
--   - conferir a modelagem esperada (tabelas, colunas, FKs e índices);
--   - ambientes onde o ddl-auto é "validate" ou "none" e as tabelas precisam
--     ser criadas manualmente.
--
-- Os nomes de colunas e constraints são os mesmos gerados pelo Hibernate a
-- partir de model/Categoria.java, model/Produto.java e model/Movimentacao.java.
-- Se alterar uma entidade, atualize este script junto.
-- ==========================================================================

-- 3.1) Categorias
CREATE TABLE IF NOT EXISTS categorias (
    id        BIGSERIAL    PRIMARY KEY,
    nome      VARCHAR(80)  NOT NULL,
    descricao VARCHAR(255),
    CONSTRAINT uk_categoria_nome UNIQUE (nome)
);

-- 3.2) Produtos (cada produto pertence a uma categoria)
CREATE TABLE IF NOT EXISTS produtos (
    id                    BIGSERIAL     PRIMARY KEY,
    nome                  VARCHAR(120)  NOT NULL,
    codigo_barras         VARCHAR(50),                 -- opcional; unicidade validada pela aplicação
    preco                 NUMERIC(10,2),               -- opcional; >= 0 (validado pela aplicação)
    quantidade_em_estoque INTEGER       NOT NULL DEFAULT 0,
    estoque_minimo        INTEGER       NOT NULL DEFAULT 5,
    categoria_id          BIGINT        NOT NULL,
    CONSTRAINT fk_produto_categoria FOREIGN KEY (categoria_id)
        REFERENCES categorias (id)
);

CREATE INDEX IF NOT EXISTS idx_produto_categoria ON produtos (categoria_id);

-- 3.3) Movimentações (histórico de entradas e saídas de cada produto)
--      quantidade_em_estoque do produto SEMPRE é o resultado das movimentações.
CREATE TABLE IF NOT EXISTS movimentacoes (
    id                BIGSERIAL    PRIMARY KEY,
    produto_id        BIGINT       NOT NULL,
    tipo              VARCHAR(10)  NOT NULL,            -- 'ENTRADA' | 'SAIDA'
    quantidade        INTEGER      NOT NULL,            -- sempre > 0 (validado pela aplicação)
    data_movimentacao TIMESTAMP    NOT NULL,
    observacao        VARCHAR(255),
    CONSTRAINT fk_movimentacao_produto FOREIGN KEY (produto_id)
        REFERENCES produtos (id)
);

CREATE INDEX IF NOT EXISTS idx_movimentacao_produto ON movimentacoes (produto_id);