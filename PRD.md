# Documento de Requisitos do Produto (PRD) - Sistema MEI

**Status do Projeto:** `MVP CONCLUÍDO (100%)`  
**Versão:** 1.0.0  
**Data da Última Atualização:** Setembro de 2026  
**Tecnologias Base:** Java 17, Spring Boot 3, Spring Security (JWT), Spring Data JPA, H2 Database  

---

## 1. Visão Geral do Produto

O **Sistema MEI** é uma solução de backend RESTful projetada para auxiliar Microempreendedores Individuais (MEI) na gestão simplificada de produtos, estoque, vendas, clientes e controle do limite de faturamento anual permitido por lei.

---

## 2. Histórias de Usuário & Status de Entrega (MVP)

| ID | História de Usuário | Descrição | Status |
| :--- | :--- | :--- | :---: |
| **US01** | Autenticação & Segurança | Registro, login e geração de Token JWT (Bearer) para proteção stateless de todas as rotas da API. | **CONCLUÍDO** |
| **US02** | Gestão de Itens/Produtos | Cadastro, edição, busca, tratamento financeiro em `BigDecimal` e exclusão lógica (**Soft Delete** via `ativo = false`). | **CONCLUÍDO** |
| **US03** | Gestão de Clientes | Cadastro e manutenção de clientes para associação opcional nas vendas. | **CONCLUÍDO** |
| **US04** | Registro de Vendas | Emissão de vendas com abatimento automático de estoque e cálculo de subtotal/total. | **CONCLUÍDO** |
| **US05** | Cancelamento de Venda | Cancelamento de vendas realizadas com devolução automática do saldo ao estoque de cada item. | **CONCLUÍDO** |
| **US06** | Emissão de Recibos | Geração de recibo textual detalhado da venda para envio/impressão ao cliente. | **CONCLUÍDO** |
| **US07** | Relatório de Faturamento MEI | Apuração do faturamento por período, ticket médio e percentual de teto de faturamento MEI atingido (limite de R$ 81.000,00). | **CONCLUÍDO** |

---

## 3. Arquitetura e Decisões Técnicas

* **Soft Delete:** Para preservar o histórico financeiro de vendas já efetuadas, produtos excluídos não são deletados do banco de dados (`tb_item`), apenas sinalizados com `ativo = false`.
* **Precisão Monetária:** Todos os valores numéricos referentes a preços, custos e totais foram padronizados para o tipo `BigDecimal` com arredondamento `RoundingMode.HALF_UP` a fim de evitar imprecisões decimais de ponto flutuante.
* **Segurança Stateless:** Implementada via `Spring Security` e `JJWT`. Rotas sob `/api/auth/**` e `/h2-console/**` permanecem públicas; demais endpoints exigem cabeçalho `Authorization: Bearer <TOKEN>`.
* **Concorrência:** Mapeamento da anotação `@Version` no `Item.java` para controle de bloqueio otimista de estoque durante acessos simultâneos.

---

## 4. Estrutura de Endpoints da API

### Autenticação (Público)
* `POST /api/auth/registrar` - Cadastro de novo usuário MEI
* `POST /api/auth/login` - Autenticação e emissão do JWT

### Itens (Requer Token Bearer)
* `POST /api/itens` - Cadastra um novo produto
* `GET /api/itens` - Lista todos os produtos ativos
* `GET /api/itens/{id}` - Busca produto por ID
* `PUT /api/itens/{id}` - Atualiza dados de um produto
* `DELETE /api/itens/{id}` - Inativa um produto (Soft Delete)

### Clientes (Requer Token Bearer)
* `POST /api/clientes` - Cadastra um cliente
* `GET /api/clientes` - Lista todos os clientes

### Vendas e Relatórios (Requer Token Bearer)
* `POST /api/vendas` - Registra uma nova venda
* `GET /api/vendas` - Lista histórico de vendas
* `POST /api/vendas/{id}/cancelar` - Cancela uma venda e devolve o estoque
* `GET /api/vendas/{id}/recibo` - Gera o texto formatado do recibo
* `GET /api/vendas/relatorio?ano=2026&mes=9` - Relatório de faturamento e teto MEI

---

## 5. Próximos Passos (Visão de Futuro / Pós-MVP)

1. **Frontend Web / Mobile:** Desenvolvimento de interface em React ou Angular integrada às APIs REST.
2. **Exportação de Recibos em PDF:** Substituir a geração em formato texto simples por relatórios visuais estruturados.
3. **Alertas de Limite MEI:** Notificações automáticas por e-mail quando o faturamento anual atingir 80% do limite legal.