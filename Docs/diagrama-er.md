# Diagrama Entidade-Relacionamento — Sistema MEI

```mermaid
erDiagram
    tb_usuario {
        BIGSERIAL   id          PK
        VARCHAR     nome
        VARCHAR     email       UK
        VARCHAR     senha
        VARCHAR     role
    }

    tb_cliente {
        BIGSERIAL   id          PK
        VARCHAR     nome
        VARCHAR     cpf_cnpj    UK
        VARCHAR     telefone
        VARCHAR     email
    }

    tb_item {
        BIGSERIAL   id          PK
        VARCHAR     nome
        VARCHAR     sku         UK
        NUMERIC     preco_venda
        NUMERIC     custo
        INTEGER     qtd_estoque
        BOOLEAN     ativo
        BIGINT      version
    }

    tb_venda {
        BIGSERIAL   id          PK
        BIGINT      cliente_id  FK
        BIGINT      vendedor_id FK
        TIMESTAMP   data_hora
        NUMERIC     valor_total
        VARCHAR     status
    }

    tb_item_venda {
        BIGSERIAL   id                        PK
        BIGINT      venda_id                  FK
        BIGINT      item_id                   FK
        INTEGER     quantidade
        NUMERIC     preco_vendido
        NUMERIC     custo_no_momento_da_venda
        NUMERIC     sub_total
    }

    tb_usuario  ||--o{ tb_venda      : "registra"
    tb_cliente  |o--o{ tb_venda      : "identificado em"
    tb_venda    ||--|{ tb_item_venda  : "contém"
    tb_item     ||--o{ tb_item_venda  : "compõe"
```
