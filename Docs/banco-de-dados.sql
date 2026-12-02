-- =============================================================================
-- Script de Banco de Dados — Sistema MEI
-- Banco: PostgreSQL
-- Gerado a partir das entidades JPA do projeto
-- AVISO CRITICO: este script executa DROP TABLE ... CASCADE e pode apagar dados.
-- Revise integralmente e use somente em banco descartavel, com backup verificado.
-- =============================================================================

-- -----------------------------------------------------------------------------
-- 0. Criação do banco e schema (executar manualmente se necessário)
-- -----------------------------------------------------------------------------

-- CREATE DATABASE sistema_mei
--     WITH ENCODING = 'UTF8'
--          LC_COLLATE = 'pt_BR.UTF-8'
--          LC_CTYPE   = 'pt_BR.UTF-8'
--          TEMPLATE   = template0;

-- \c sistema_mei;

-- -----------------------------------------------------------------------------
-- 1. Limpeza (ordem inversa das dependências, útil para recriar o banco)
-- -----------------------------------------------------------------------------

DROP TABLE IF EXISTS tb_item_venda CASCADE;
DROP TABLE IF EXISTS tb_venda      CASCADE;
DROP TABLE IF EXISTS tb_item       CASCADE;
DROP TABLE IF EXISTS tb_cliente    CASCADE;
DROP TABLE IF EXISTS tb_usuario    CASCADE;


-- =============================================================================
-- 2. Tabelas
-- =============================================================================

-- -----------------------------------------------------------------------------
-- 2.1. tb_usuario
--   Armazena os usuários do sistema (MEI / Vendedor).
--   A senha é salva com hash BCrypt gerado pelo Spring Security.
-- -----------------------------------------------------------------------------
CREATE TABLE tb_usuario (
    id    BIGSERIAL    NOT NULL,
    nome  VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    role  VARCHAR(32)  NOT NULL DEFAULT 'ROLE_VENDEDOR',

    CONSTRAINT pk_usuario       PRIMARY KEY (id),
    CONSTRAINT uq_usuario_email UNIQUE      (email),
    CONSTRAINT ck_usuario_role  CHECK       (role IN ('ROLE_MEI', 'ROLE_VENDEDOR'))
);

COMMENT ON TABLE  tb_usuario       IS 'Usuários do sistema (MEI e Vendedores).';
COMMENT ON COLUMN tb_usuario.senha IS 'Hash BCrypt — nunca armazene texto puro.';
COMMENT ON COLUMN tb_usuario.role  IS 'Perfil de acesso: ROLE_MEI ou ROLE_VENDEDOR.';


-- -----------------------------------------------------------------------------
-- 2.2. tb_cliente
--   Clientes cadastrados no sistema.
--   CPF ou CNPJ é obrigatório e único.
-- -----------------------------------------------------------------------------
CREATE TABLE tb_cliente (
    id         BIGSERIAL    NOT NULL,
    nome       VARCHAR(150) NOT NULL,
    cpf_cnpj   VARCHAR(18)  NOT NULL,
    telefone   VARCHAR(20),
    email      VARCHAR(150),

    CONSTRAINT pk_cliente          PRIMARY KEY (id),
    CONSTRAINT uq_cliente_cpf_cnpj UNIQUE      (cpf_cnpj)
);

COMMENT ON TABLE  tb_cliente          IS 'Clientes cadastrados no estabelecimento.';
COMMENT ON COLUMN tb_cliente.cpf_cnpj IS 'CPF (11 dígitos) ou CNPJ (14 dígitos) sem formatação ou com máscara padrão.';


-- -----------------------------------------------------------------------------
-- 2.3. tb_item
--   Produtos/serviços disponíveis para venda.
--   O campo `version` é gerenciado pelo Hibernate (@Version) para controle
--   de concorrência otimista — não altere manualmente.
-- -----------------------------------------------------------------------------
CREATE TABLE tb_item (
    id           BIGSERIAL      NOT NULL,
    nome         VARCHAR(150)   NOT NULL,
    sku          VARCHAR(60),
    preco_venda  NUMERIC(15, 2) NOT NULL,
    custo        NUMERIC(15, 2),
    qtd_estoque  INTEGER        NOT NULL DEFAULT 0,
    ativo        BOOLEAN        NOT NULL DEFAULT TRUE,
    version      BIGINT         NOT NULL DEFAULT 0,

    CONSTRAINT pk_item          PRIMARY KEY (id),
    CONSTRAINT uq_item_sku      UNIQUE      (sku),
    CONSTRAINT ck_item_preco    CHECK       (preco_venda > 0),
    CONSTRAINT ck_item_custo    CHECK       (custo IS NULL OR custo >= 0),
    CONSTRAINT ck_item_estoque  CHECK       (qtd_estoque >= 0)
);

COMMENT ON TABLE  tb_item         IS 'Produtos e serviços disponíveis para venda.';
COMMENT ON COLUMN tb_item.sku     IS 'Código único do produto (Stock Keeping Unit).';
COMMENT ON COLUMN tb_item.version IS 'Controle de concorrência otimista gerenciado pelo Hibernate. Não altere manualmente.';
COMMENT ON COLUMN tb_item.ativo   IS 'Soft-delete: FALSE oculta o item sem remover o histórico de vendas.';


-- -----------------------------------------------------------------------------
-- 2.4. tb_venda
--   Cabeçalho de cada venda registrada.
--   O cliente pode ser nulo (venda balcão sem identificação).
--   O status é armazenado como texto: 'REALIZADA' ou 'CANCELADA'.
-- -----------------------------------------------------------------------------
CREATE TABLE tb_venda (
    id           BIGSERIAL      NOT NULL,
    cliente_id   BIGINT,
    vendedor_id  BIGINT,
    data_hora    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    valor_total  NUMERIC(15, 2),
    status       VARCHAR(20)    NOT NULL DEFAULT 'REALIZADA',

    CONSTRAINT pk_venda           PRIMARY KEY (id),
    CONSTRAINT fk_venda_cli       FOREIGN KEY (cliente_id)  REFERENCES tb_cliente  (id),
    CONSTRAINT fk_venda_vendedor  FOREIGN KEY (vendedor_id) REFERENCES tb_usuario  (id),
    CONSTRAINT ck_venda_status    CHECK       (status IN ('REALIZADA', 'CANCELADA'))
);

COMMENT ON TABLE  tb_venda              IS 'Cabeçalho das vendas realizadas.';
COMMENT ON COLUMN tb_venda.status       IS 'Estado da venda: REALIZADA (padrão) ou CANCELADA.';
COMMENT ON COLUMN tb_venda.cliente_id   IS 'Nullable: venda de balcão sem identificação de cliente é permitida.';
COMMENT ON COLUMN tb_venda.vendedor_id  IS 'Usuário (MEI ou Vendedor) que registrou a venda.';


-- -----------------------------------------------------------------------------
-- 2.5. tb_item_venda
--   Linhas de cada venda (relacionamento N:N entre tb_venda e tb_item).
--   O preço e o custo são "fotografados" no momento da venda para preservar
--   o histórico mesmo que o item seja atualizado posteriormente (RN06).
-- -----------------------------------------------------------------------------
CREATE TABLE tb_item_venda (
    id                       BIGSERIAL      NOT NULL,
    venda_id                 BIGINT         NOT NULL,
    item_id                  BIGINT         NOT NULL,
    quantidade               INTEGER        NOT NULL,
    preco_vendido            NUMERIC(15, 2) NOT NULL,
    custo_no_momento_da_venda NUMERIC(15, 2),
    sub_total                NUMERIC(15, 2) NOT NULL,

    CONSTRAINT pk_item_venda        PRIMARY KEY (id),
    CONSTRAINT fk_iv_venda          FOREIGN KEY (venda_id) REFERENCES tb_venda (id),
    CONSTRAINT fk_iv_item           FOREIGN KEY (item_id)  REFERENCES tb_item  (id),
    CONSTRAINT ck_iv_quantidade     CHECK       (quantidade >= 1),
    CONSTRAINT ck_iv_preco_vendido  CHECK       (preco_vendido > 0),
    CONSTRAINT ck_iv_sub_total      CHECK       (sub_total >= 0)
);

COMMENT ON TABLE  tb_item_venda                       IS 'Itens que compõem cada venda.';
COMMENT ON COLUMN tb_item_venda.preco_vendido         IS 'Preço unitário praticado no momento da venda (imutável após registro).';
COMMENT ON COLUMN tb_item_venda.custo_no_momento_da_venda IS 'Custo do produto no momento da venda para cálculo de margem.';
COMMENT ON COLUMN tb_item_venda.sub_total             IS 'Calculado como: quantidade × preco_vendido.';


-- =============================================================================
-- 3. Índices de apoio a consultas frequentes
-- =============================================================================

-- Busca de vendas por período (faturamento e fluxo de caixa)
CREATE INDEX idx_venda_data_hora  ON tb_venda     (data_hora);

-- Filtro por status (REALIZADA / CANCELADA)
CREATE INDEX idx_venda_status     ON tb_venda     (status);

-- Busca de vendas por operador/vendedor
CREATE INDEX idx_venda_vendedor   ON tb_venda     (vendedor_id);

-- Busca de itens da venda (consultas de detalhe e cancelamento)
CREATE INDEX idx_iv_venda         ON tb_item_venda (venda_id);
CREATE INDEX idx_iv_item          ON tb_item_venda (item_id);

-- Busca de itens ativos no estoque
CREATE INDEX idx_item_ativo       ON tb_item      (ativo);


-- =============================================================================
-- 4. Dados iniciais — usuário administrador MEI
--   Senha padrão: 'mei@123'  →  hash BCrypt gerado externamente.
--   ALTERE a senha imediatamente após o primeiro acesso.
-- =============================================================================

INSERT INTO tb_usuario (nome, email, senha, role)
VALUES (
    'Administrador MEI',
    'admin@sistemamei.com.br',
    '$2a$10$7EqJtq98hPqEX7fNZaFWoO2oBiI3f2EWVL1rCJAUFdGQG8k9JeBSO',  -- mei@123
    'ROLE_MEI'
);


-- =============================================================================
-- 5. View auxiliar — Faturamento por mês
--   Facilita as consultas de faturamento acumulado do MEI.
--   Considera apenas vendas com status REALIZADA.
-- =============================================================================

CREATE OR REPLACE VIEW vw_faturamento_mensal AS
SELECT
    DATE_TRUNC('month', v.data_hora)::DATE AS mes,
    COUNT(v.id)                            AS qtd_vendas,
    SUM(v.valor_total)                     AS faturamento_bruto
FROM tb_venda v
WHERE v.status = 'REALIZADA'
GROUP BY DATE_TRUNC('month', v.data_hora)
ORDER BY mes;

COMMENT ON VIEW vw_faturamento_mensal IS 'Faturamento bruto agrupado por mês (apenas vendas REALIZADAS).';


-- =============================================================================
-- Fim do script
-- =============================================================================
