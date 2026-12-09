-- V2: tabelas da loja (03-Modelo de dados, seção 4) e índices (seção 5).
-- Regra do Flyway: um arquivo que já rodou nunca é editado; mudanças viram um arquivo novo (V3, V4...).
-- As tabelas da IA (vector_store e SPRING_AI_CHAT_MEMORY) são criadas pelo Spring AI, não aqui.

-- ===== Módulo catalogo =====

-- Categorias em dois níveis na mesma tabela (D01): grupo grande sem pai; subcategoria com pai.
CREATE TABLE categoria (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome             VARCHAR(60) NOT NULL,
    categoria_pai_id BIGINT REFERENCES categoria (id),
    -- Nome único dentro do mesmo pai. "NULLS NOT DISTINCT" faz a regra valer também
    -- entre os grupos grandes, que têm pai vazio (NULL).
    CONSTRAINT uq_categoria_nome_pai UNIQUE NULLS NOT DISTINCT (nome, categoria_pai_id)
);

CREATE TABLE produto (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome                 VARCHAR(120)  NOT NULL,
    marca                VARCHAR(60)   NOT NULL,
    descricao            TEXT          NOT NULL,
    -- Sempre uma subcategoria: regra conferida pelo seed e pelo CatalogoService.
    categoria_id         BIGINT        NOT NULL REFERENCES categoria (id),
    -- Dinheiro em NUMERIC, nunca em float, que arredonda centavos.
    preco                NUMERIC(10,2) NOT NULL CHECK (preco > 0),
    quantidade_embalagem NUMERIC(10,2) NOT NULL CHECK (quantidade_embalagem > 0),
    unidade              VARCHAR(3)    NOT NULL CHECK (unidade IN ('g', 'kg', 'ml', 'L', 'un')),
    ingredientes         TEXT          NOT NULL,
    -- Lactose e glúten como campos próprios (D05).
    contem_lactose       BOOLEAN       NOT NULL,
    contem_gluten        BOOLEAN       NOT NULL,
    -- Zero = "Indisponível" (HU-02).
    estoque              INTEGER       NOT NULL CHECK (estoque >= 0),
    imagem_url           VARCHAR(255),
    -- Detalhes que variam por produto, ex.: {"torra": "média"} (D06).
    atributos            JSONB,
    -- Gerada pelo seed a partir da data atual (D07).
    data_validade        DATE          NOT NULL
);

-- Lista fixa de 8 grupos, criada pelo seed (D03).
CREATE TABLE alergenico (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE produto_alergenico (
    produto_id    BIGINT      NOT NULL REFERENCES produto (id),
    alergenico_id BIGINT      NOT NULL REFERENCES alergenico (id),
    -- "Contém" ou "Pode conter" (D04).
    tipo          VARCHAR(12) NOT NULL CHECK (tipo IN ('CONTEM', 'PODE_CONTER')),
    -- Um produto não pode ter o mesmo alergênico duas vezes.
    PRIMARY KEY (produto_id, alergenico_id)
);

-- ===== Módulo compartilhado =====

-- Só o necessário (D12; LGPD, princípio da necessidade).
CREATE TABLE usuario (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome      VARCHAR(100) NOT NULL,
    email     VARCHAR(150) NOT NULL UNIQUE,
    criado_em TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- ===== Módulo carrinho =====

-- Um carrinho por usuário.
CREATE TABLE carrinho (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id    BIGINT      NOT NULL UNIQUE REFERENCES usuario (id),
    atualizado_em TIMESTAMPTZ NOT NULL
);

-- Sem preço: o total usa sempre o preço atual do produto (D08).
CREATE TABLE item_carrinho (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    carrinho_id BIGINT  NOT NULL REFERENCES carrinho (id),
    produto_id  BIGINT  NOT NULL REFERENCES produto (id),
    quantidade  INTEGER NOT NULL CHECK (quantidade > 0),
    -- Um produto por linha: adicionar de novo soma a quantidade (D08).
    -- Esta regra também cria o índice (carrinho_id, produto_id) da seção 5.
    CONSTRAINT uq_item_carrinho_produto UNIQUE (carrinho_id, produto_id)
);

-- ===== Módulo pedidos =====

-- O id é o número do pedido (HU-04). O status só muda por PedidosService.avancarStatus() (D11).
CREATE TABLE pedido (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id           BIGINT        NOT NULL REFERENCES usuario (id),
    status               VARCHAR(20)   NOT NULL DEFAULT 'RECEBIDO'
        CHECK (status IN ('RECEBIDO', 'EM_SEPARACAO', 'SAIU_PARA_ENTREGA', 'ENTREGUE', 'CANCELADO')),
    total                NUMERIC(10,2) NOT NULL,
    criado_em            TIMESTAMPTZ   NOT NULL,
    status_atualizado_em TIMESTAMPTZ   NOT NULL
);

-- Nome e preço copiados no momento da compra (snapshot, D09).
CREATE TABLE item_pedido (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pedido_id      BIGINT        NOT NULL REFERENCES pedido (id),
    produto_id     BIGINT        NOT NULL REFERENCES produto (id),
    nome_produto   VARCHAR(120)  NOT NULL,
    preco_unitario NUMERIC(10,2) NOT NULL,
    quantidade     INTEGER       NOT NULL CHECK (quantidade > 0)
);

-- ===== Índices (seção 5) =====
-- Chaves primárias e campos únicos já ganham índice automaticamente.

CREATE INDEX idx_produto_categoria ON produto (categoria_id);   -- filtro por categoria (HU-01)
CREATE INDEX idx_pedido_usuario ON pedido (usuario_id);         -- "Meus pedidos" e HU-09
CREATE INDEX idx_item_pedido_pedido ON item_pedido (pedido_id); -- itens de um pedido
