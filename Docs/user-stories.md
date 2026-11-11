# Histórias de usuário — Sistema MEI

Este documento mantém as histórias de produto e registra o estado conferido no código. “Parcial” significa que existe uma parte da capacidade descrita; “Planejado” identifica requisitos sem implementação correspondente.

## Autenticação e segurança

### US01 — Realizar login
**Prioridade:** Must · **Estado:** Implementado

Como usuário MEI ou vendedor, quero entrar com e-mail e senha para acessar as funcionalidades permitidas. O backend retorna um JWT; as senhas são armazenadas com BCrypt.

### US02 — Controlar permissões por perfil
**Prioridade:** Must · **Estado:** Implementado

Como MEI, quero que as operações sejam autorizadas por perfil para que vendedores não executem ações administrativas. Os controllers aplicam regras para `ROLE_MEI` e `ROLE_VENDEDOR`.

### US14 — Rejeitar JWT inválido ou expirado
**Prioridade:** Must · **Estado:** Implementado; sem teste automatizado específico de expiração

Como desenvolvedor, quero que tokens inválidos ou expirados não autentiquem a requisição. `JwtService` valida a assinatura e a expiração; a chamada protegida sem autenticação válida é rejeitada.

### US17 — Entrar com Google
**Prioridade:** Should · **Estado:** Implementado

Como usuário, quero autenticar com minha conta Google para acessar o sistema sem cadastrar senha local. O login usa OAuth2/OIDC; novos usuários são criados com perfil vendedor.

## Produtos e estoque

### US03 — Gerenciar produtos
**Prioridade:** Must · **Estado:** Implementado

Como MEI, quero cadastrar, consultar, atualizar e desativar produtos para manter o catálogo atualizado. A desativação é lógica.

### US05 — Consultar estoque
**Prioridade:** Must · **Estado:** Implementado

Como MEI ou vendedor, quero consultar os itens e suas quantidades disponíveis antes de registrar uma venda.

### US06 — Atualizar estoque
**Prioridade:** Must · **Estado:** Implementado por atualização de item

Como MEI, quero corrigir a quantidade em estoque atualizando os dados do item. Não há endpoint separado para ajuste de estoque.

## Clientes

### US04 — Cadastrar e consultar clientes
**Prioridade:** Must · **Estado:** Parcial — criar, listar e buscar por ID disponíveis

Como MEI ou vendedor, quero cadastrar e consultar clientes para associá-los às vendas. Atualização e exclusão de clientes não estão disponíveis.

## Vendas e recibos

### US07 — Registrar venda
**Prioridade:** Must · **Estado:** Implementado

Como MEI ou vendedor, quero registrar uma venda com um ou mais itens e cliente opcional. O backend calcula subtotais e total e associa a venda ao usuário autenticado.

### US08 — Validar estoque na venda
**Prioridade:** Must · **Estado:** Implementado

Como usuário que registra uma venda, quero que o sistema rejeite itens inativos ou quantidades acima do estoque disponível para preservar a integridade dos saldos.

### US09 — Cancelar venda
**Prioridade:** Must · **Estado:** Implementado para MEI

Como MEI, quero cancelar uma venda registrada para corrigir uma operação. Uma venda já cancelada não pode ser cancelada novamente.

### US10 — Restaurar estoque após cancelamento
**Prioridade:** Must · **Estado:** Implementado

Como MEI, quero que o cancelamento de uma venda devolva ao estoque as quantidades anteriormente vendidas.

### US11 — Emitir recibo
**Prioridade:** Should · **Estado:** Implementado como texto simples

Como MEI ou vendedor, quero emitir um recibo textual de uma venda como comprovante da operação.

## Faturamento, erros e concorrência

### US12 — Consultar fluxo de caixa
**Prioridade:** Must · **Estado:** Planejado

Como MEI, quero consultar entradas e saídas dentro de um período para acompanhar o caixa. O código atual oferece relatório de faturamento por ano e mês opcional, não um fluxo de caixa com intervalo de datas.

### US13 — Consultar faturamento
**Prioridade:** Must · **Estado:** Implementado

Como MEI, quero consultar faturamento, quantidade de vendas, ticket médio e percentual do limite anual para acompanhar o negócio.

### US15 — Padronizar respostas de erro
**Prioridade:** Must · **Estado:** Parcial

Como consumidor da API, quero respostas previsíveis para validações e regras de negócio. O handler atual padroniza esses casos; não trata globalmente todos os tipos de erro previstos nos requisitos.

### US16 — Tratar conflitos de concorrência
**Prioridade:** Must · **Estado:** Parcial

Como MEI, quero que alterações concorrentes não sobrescrevam dados silenciosamente. A entidade `Item` usa `@Version`, mas não há tratamento específico configurado para responder `409 Conflict`.

## Resumo

| ID | Módulo | Estado |
|---|---|---|
| US01 | Autenticação local | Implementado |
| US02 | RBAC | Implementado |
| US03 | Produtos | Implementado |
| US04 | Clientes | Parcial |
| US05 | Consulta de estoque | Implementado |
| US06 | Ajuste de estoque | Implementado por atualização de item |
| US07 | Registro de venda | Implementado |
| US08 | Validação de estoque | Implementado |
| US09 | Cancelamento | Implementado |
| US10 | Restauração de estoque | Implementado |
| US11 | Recibo | Implementado |
| US12 | Fluxo de caixa | Planejado |
| US13 | Faturamento | Implementado |
| US14 | JWT expirado | Implementado; sem teste específico |
| US15 | Respostas de erro | Parcial |
| US16 | Concorrência | Parcial |
| US17 | Google OIDC | Implementado |

## Personas

| Persona | Descrição |
|---|---|
| MEI | Proprietário/administrador do negócio; perfil administrativo `ROLE_MEI`. |
| Vendedor | Usuário operacional; perfil `ROLE_VENDEDOR`. |
| Desenvolvedor | Consumidor técnico da API. |
