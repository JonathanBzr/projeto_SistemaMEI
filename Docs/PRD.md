# Documento de Requisitos do Produto (PRD) — Sistema MEI

**Nome do Produto:** Sistema MEI
**Tipo:** API RESTful para gestão simplificada de pequenos negócios
**Status do Projeto:** `MVP PARCIALMENTE IMPLEMENTADO`
**Versão:** `1.3.0`
**Data da Última Atualização:** Outubro de 2026
**Tecnologias Base:** Java 17, Spring Boot 3.2.5, Spring Security, JWT (JJWT 0.11.5), OAuth2/OIDC Google, Spring Data JPA e PostgreSQL. H2 é reservado aos testes automatizados.

> **Como interpretar este PRD:** os requisitos abaixo registram o escopo desejado do produto e não significam que todas as funcionalidades estejam implementadas. Use a tabela de estado atual e a documentação técnica em `Docs/` para confirmar o comportamento disponível.

| Área | Estado verificado |
|---|---|
| Autenticação | Login/registro por e-mail e senha com JWT e login Google via OAuth2/OIDC implementados. |
| RBAC | Roles MEI e Vendedor aplicadas nos endpoints e cobertas por testes automatizados. |
| Itens/estoque | Cadastro, consulta, atualização e desativação lógica de itens; baixa em venda e restauração no cancelamento. |
| Clientes | Cadastro, listagem e busca por ID; atualização e exclusão não implementadas. |
| Vendas | Registro, listagem geral para MEI, listagem própria para vendedor, cancelamento e recibo implementados. |
| Financeiro | Relatório de faturamento por ano e mês opcional; não há fluxo de caixa com intervalo de datas. |
| Erros/concorrência | Validações e regras de negócio retornam resposta padronizada 400; `@Version` existe, sem tratamento específico de conflito 409. |
| Swagger/OpenAPI | Não configurado no projeto. |

---

# 1. Visão Geral do Produto

O **Sistema MEI** é uma solução de backend RESTful desenvolvida para auxiliar Microempreendedores Individuais na gestão simplificada de suas operações comerciais.

O sistema permite controlar **usuários, produtos, estoque, clientes e vendas**, além de fornecer mecanismos básicos de acompanhamento financeiro e controle do faturamento anual.

O objetivo principal do produto é centralizar operações comuns de pequenos negócios em uma API segura, validada e organizada, reduzindo erros manuais no controle de estoque e vendas.

A API foi projetada para ser consumida posteriormente por aplicações web, desktop ou mobile.

---

# 2. Problema

Pequenos empreendedores frequentemente realizam o controle de produtos, estoque e vendas de maneira manual ou utilizando ferramentas que não foram desenvolvidas especificamente para suas necessidades.

Esse cenário pode causar problemas como:

* erros no cálculo de vendas;
* venda de produtos sem estoque suficiente;
* inconsistências no estoque;
* dificuldade para consultar o histórico de vendas;
* ausência de controle de usuários e permissões;
* dificuldade para acompanhar o faturamento;
* falta de padronização nas respostas de erro da aplicação.

O Sistema MEI busca solucionar esses problemas por meio de uma API centralizada, com regras de negócio e validações aplicadas no backend.

---

# 3. Objetivos do Produto

## 3.1. Objetivo Geral

Desenvolver uma API RESTful segura e estruturada para auxiliar pequenos empreendedores na gestão de produtos, estoque, clientes, vendas e informações financeiras básicas.

## 3.2. Objetivos Específicos

O sistema deve:

* permitir autenticação segura de usuários;
* controlar diferentes níveis de acesso;
* permitir o cadastro e gerenciamento de produtos;
* controlar o estoque;
* cadastrar clientes;
* registrar vendas;
* impedir vendas com estoque insuficiente;
* permitir cancelamento de vendas;
* restaurar o estoque após cancelamentos;
* gerar recibos de vendas;
* consultar informações financeiras;
* validar os dados recebidos pela API;
* fornecer respostas de erro padronizadas;
* proteger endpoints de acordo com o perfil do usuário.

---

# 4. Público-Alvo

O sistema é destinado principalmente a:

* Microempreendedores Individuais;
* pequenos comerciantes;
* proprietários de pequenos estabelecimentos;
* vendedores que trabalham em pequenos negócios;
* desenvolvedores que necessitem de uma API simples para gerenciamento de vendas e estoque.

---

# 5. Escopo do Produto

## 5.1. MVP — Fase 1 (escopo de produto)

Esta seção descreve o escopo do MVP. Consulte o estado verificado no início do documento antes de considerar qualquer requisito como entregue.

### Segurança

* autenticação por e-mail e senha;
* geração de token JWT;
* autenticação JWT para chamadas da API; o fluxo OAuth2 utiliza sessão `IF_REQUIRED`;
* controle de acesso baseado em perfil;
* armazenamento seguro de senhas utilizando hash BCrypt.

### Cadastros

* cadastro público de usuários vendedores; gerenciamento administrativo de usuários é futuro;
* gerenciamento de produtos/itens;
* gerenciamento de clientes.

### Estoque

* consulta de estoque;
* entrada de estoque;
* baixa automática após venda;
* validação de estoque disponível;
* restauração de estoque após cancelamento.

### Vendas

* registro de vendas;
* associação de cliente;
* associação de vendedor;
* inclusão de múltiplos itens;
* cálculo automático de subtotais;
* cálculo automático do valor total;
* cancelamento de vendas;
* controle do status da venda.

### Recibos

* geração de recibo simplificado;
* disponibilização do recibo por endpoint específico.

### Financeiro

* consulta do total de vendas;
* consulta por período;
* cálculo básico das receitas provenientes das vendas.

### Controle de Faturamento MEI

* acompanhamento do faturamento acumulado;
* cálculo do faturamento dentro do período;
* indicação do percentual utilizado do limite configurado;
* alerta quando o faturamento estiver próximo do limite.

> **Observação:** regras tributárias e limites legais devem ser mantidos como parâmetros configuráveis, evitando que valores legais sejam permanentemente codificados no sistema.

---

# 6. Funcionalidades Fora do MVP

As seguintes funcionalidades ficam planejadas para versões futuras:

## Fase 2

* emissão de Nota Fiscal Eletrônica;
* integração simulada ou real com serviços fiscais;
* módulo de fornecedores;
* contas a pagar;
* contas a receber;
* gestão de entregas;
* acompanhamento de pedidos;
* relatórios financeiros avançados.

## Fase 3

* dashboard web;
* aplicativo mobile;
* notificações;
* integração com meios de pagamento;
* relatórios gráficos;
* exportação de dados;
* integração com serviços externos.

---

# 7. Perfis de Usuário

O sistema possui dois perfis principais:

| Perfil       | Descrição                                                                                   |
| ------------ | ------------------------------------------------------------------------------------------- |
| **MEI**      | Proprietário ou administrador do negócio, com acesso completo às funcionalidades permitidas |
| **VENDEDOR** | Usuário responsável principalmente pelas operações de venda e consulta                      |

## 7.1. Permissões

| Funcionalidade              | MEI | Vendedor |
| --------------------------- | --- | -------- |
| Login                       | Sim | Sim |
| Gerenciar produtos          | Sim | Não |
| Alterar estoque manualmente | Sim | Não |
| Cadastrar clientes          | Sim | Sim |
| Consultar estoque           | Sim | Sim |
| Registrar venda             | Sim | Sim |
| Cancelar venda              | Sim | Não |
| Emitir recibo               | Sim | Sim |
| Consultar fluxo de caixa    | Requisito futuro | Requisito futuro |
| Consultar faturamento       | Sim | Não |
| Gerenciar usuários          | Requisito futuro | Requisito futuro |

---

# 8. Requisitos Funcionais

## RF01 — Autenticação

O sistema deve permitir que usuários autenticados realizem login utilizando e-mail e senha.

### Critérios de Aceite

1. O e-mail deve ser validado.
2. A senha deve ser obrigatória.
3. A senha armazenada no banco deve utilizar hash BCrypt.
4. Credenciais inválidas devem retornar `401 Unauthorized`.
5. Login válido deve retornar um token JWT.
6. O token deve conter informações necessárias para identificação do usuário e seu perfil.

---

## RF02 — Autorização

O sistema deve controlar o acesso aos endpoints de acordo com o perfil do usuário.

### Critérios de Aceite

1. Endpoints protegidos devem exigir autenticação.
2. Usuários sem permissão devem receber `403 Forbidden`.
3. O perfil deve ser obtido a partir das informações presentes no contexto de autenticação.
4. O acesso não deve depender apenas de informações enviadas pelo cliente.

---

## RF03 — Gerenciamento de Produtos

O MEI deve poder cadastrar, consultar, atualizar e desativar produtos.

### Dados mínimos

* ID;
* nome;
* SKU (obrigatório e único);
* preço de venda;
* custo;
* quantidade em estoque;
* flag `ativo` (soft-delete);
* versão para controle de concorrência.

### Critérios de Aceite

1. Nome não pode ser vazio.
2. SKU é obrigatório e deve ser único.
3. Preço de venda deve ser maior ou igual a zero (`@Min(0)`).
4. Custo não pode ser negativo (`@Min(0)`).
5. Quantidade em estoque não pode ser negativa (`@Min(0)`).
6. Vendedores não podem cadastrar, alterar ou desativar produtos.
7. A exclusão é lógica (soft-delete): o campo `ativo` é definido como `false`, preservando o histórico de vendas.

---

# 9. RF04 — Gerenciamento de Clientes

O sistema deve permitir o cadastro e consulta de clientes.

### Dados

* ID;
* nome;
* CPF ou CNPJ;
* telefone (opcional);
* e-mail (opcional).

### Critérios de Aceite

1. Nome deve ser obrigatório.
2. CPF deve conter exatamente 11 dígitos numéricos (sem formatação).
3. CNPJ deve conter exatamente 14 dígitos numéricos (sem formatação).
4. CPF/CNPJ deve ser único no sistema.
5. Dados inválidos devem retornar `400 Bad Request`.

---

# 10. RF05 — Controle de Estoque

O sistema deve controlar a quantidade disponível de cada produto.

### Critérios de Aceite

1. O estoque não pode assumir valores negativos.
2. Uma venda deve reduzir automaticamente o estoque.
3. Uma venda não pode ser concluída caso não exista quantidade suficiente.
4. O MEI pode realizar alterações manuais de estoque.
5. Vendedores podem consultar o estoque.
6. Operações concorrentes devem ser tratadas pelo mecanismo de controle de versão.

---

# 11. RF06 — Registro de Venda

O sistema deve permitir o registro de vendas contendo um ou mais produtos.

### Dados mínimos

* cliente (opcional — venda de balcão sem identificação é permitida);
* data e hora (gerada automaticamente);
* itens;
* quantidade;
* preço unitário (capturado no momento da venda);
* custo no momento da venda (capturado para cálculo de margem);
* subtotal;
* valor total;
* status.

### Critérios de Aceite

1. A venda deve possuir pelo menos um item.
2. A quantidade de cada item deve ser maior ou igual a `1`.
3. O produto deve existir e estar ativo.
4. O estoque deve ser suficiente.
5. O subtotal deve ser calculado automaticamente (`quantidade × precoVenda`).
6. O valor total deve ser calculado automaticamente (soma dos subtotais).
7. O preço e o custo utilizados na venda devem ser capturados no momento da operação e preservados imutáveis.
8. O estoque deve ser atualizado dentro da mesma transação da venda.
9. Uma venda registrada com sucesso deve possuir status `REALIZADA`.

---

# 12. RF07 — Cancelamento de Venda

O sistema deve permitir o cancelamento de uma venda conforme as regras definidas pelo negócio.

### Critérios de Aceite

1. Somente vendas válidas podem ser canceladas.
2. Uma venda já cancelada não pode ser cancelada novamente.
3. O status deve mudar para `CANCELADA`.
4. O estoque deve ser restaurado exatamente na quantidade vendida.
5. O valor da venda cancelada não deve continuar compondo o fluxo de caixa considerado nas consultas.
6. A operação deve ocorrer dentro de uma transação.
7. O sistema deve registrar a data e hora do cancelamento.

---

# 13. RF08 — Recibo de Venda

O sistema deve permitir a geração de um recibo simplificado.

O recibo deve conter:

* identificação do estabelecimento;
* identificação da venda;
* data e hora;
* vendedor;
* cliente, quando informado;
* produtos;
* quantidades;
* preços unitários;
* subtotais;
* valor total;
* status da venda.

---

# 14. RF09 — Fluxo de Caixa

O sistema deve disponibilizar informações básicas sobre as receitas geradas pelas vendas.

### Critérios de Aceite

1. O MEI deve poder consultar o total vendido.
2. A consulta deve aceitar período inicial e final.
3. Vendas canceladas não devem ser consideradas como receita válida.
4. O resultado deve apresentar o valor total utilizando precisão monetária adequada.

---

# 15. RF10 — Controle de Faturamento

O sistema deve permitir o acompanhamento do faturamento do negócio.

### Critérios de Aceite

1. O sistema deve calcular o faturamento acumulado no período.
2. O limite utilizado deve ser configurável.
3. O sistema deve calcular o percentual utilizado.
4. O sistema deve informar o valor restante disponível.
5. O sistema deve apresentar alerta quando o faturamento atingir um percentual de atenção configurado.
6. O sistema não deve assumir que regras tributárias são permanentes ou imutáveis.

---

# 16. Regras de Negócio

## RN01 — Valores Monetários

Todos os valores financeiros devem utilizar `BigDecimal`.

Não deve ser utilizado `Double` ou `Float` para representar preços, custos, subtotais ou valores totais.

---

## RN02 — Estoque

A quantidade disponível de um produto nunca pode ser inferior a zero.

---

## RN03 — Venda sem Estoque

Caso a quantidade solicitada seja maior que o estoque disponível, a venda deve ser rejeitada.

Resposta esperada:

```http
400 Bad Request
```

ou, caso a falha seja causada por conflito de concorrência:

```http
409 Conflict
```

---

## RN04 — Concorrência

O sistema deve utilizar controle de concorrência otimista para impedir inconsistências no estoque.

A entidade `Item` deve possuir um campo de versão utilizando `@Version`.

Quando duas operações tentarem modificar simultaneamente o mesmo registro, o sistema deverá detectar o conflito.

O conflito deve ser tratado e convertido para:

```http
409 Conflict
```

---

## RN05 — Cancelamento

Uma venda cancelada não pode ser cancelada novamente.

Tentativas de cancelar uma venda já cancelada devem retornar erro de regra de negócio.

---

## RN06 — Integridade da Venda

O preço registrado em uma venda deve ser preservado mesmo que o preço atual do produto seja alterado posteriormente.

Dessa forma, o histórico da venda permanece consistente.

---

## RN07 — Transações

As operações de venda e cancelamento devem ser executadas de maneira transacional.

Uma operação não deve atualizar parcialmente o estoque e falhar antes de concluir a venda.

---

# 17. Tratamento de Erros

A API deve possuir um mecanismo centralizado de tratamento de exceções.

O padrão de resposta deve possuir estrutura semelhante a:

```json
{
  "timestamp": "2026-09-23T00:10:22.027801200Z",
  "status": 400,
  "erro": "Erro de Validação",
  "mensagem": "Um ou mais campos contêm valores inválidos",
  "detalhes": [
    "nome: O nome é obrigatório"
  ]
}
```

## Principais códigos HTTP

| Código                      | Situação                                      |
| --------------------------- | --------------------------------------------- |
| `200 OK`                    | Operação realizada com sucesso                |
| `201 Created`               | Recurso criado                                |
| `204 No Content`            | Operação realizada sem conteúdo de retorno    |
| `400 Bad Request`           | Dados inválidos ou regra de negócio           |
| `401 Unauthorized`          | Usuário não autenticado ou token inválido     |
| `403 Forbidden`             | Usuário autenticado sem permissão             |
| `404 Not Found`             | Recurso não encontrado                        |
| `409 Conflict`              | Conflito de concorrência ou recurso duplicado |
| `500 Internal Server Error` | Erro interno inesperado                       |

---

# 18. Casos de Exceção

## 18.1. Estoque Insuficiente

**Cenário:** usuário tenta vender quantidade superior ao estoque.

**Resultado esperado:**

```http
400 Bad Request
```

Mensagem:

```text
Estoque insuficiente para o item informado.
```

---

## 18.2. Conflito de Concorrência

**Cenário:** dois usuários tentam modificar simultaneamente o mesmo produto.

**Resultado esperado:**

```http
409 Conflict
```

Mensagem:

```text
O produto foi alterado por outra operação. Tente novamente.
```

---

## 18.3. Token Expirado

**Cenário:** usuário realiza uma requisição utilizando JWT expirado.

**Resultado esperado:**

```http
401 Unauthorized
```

---

## 18.4. Produto Inexistente

**Cenário:** venda referencia um produto que não existe.

**Resultado esperado:**

```http
404 Not Found
```

---

## 18.5. Venda Já Cancelada

**Cenário:** usuário tenta cancelar novamente uma venda cancelada.

**Resultado esperado:**

```http
400 Bad Request
```

---

# 19. Arquitetura do Sistema

A aplicação deve utilizar uma arquitetura organizada em camadas.

```text
Cliente
   │
   ▼
Controller
   │
   ▼
Service
   │
   ├── Regras de Negócio
   ├── Validações
   └── Transações
   │
   ▼
Repository
   │
   ▼
Banco de Dados
```

## Camadas

### Controller

Responsável por:

* receber requisições HTTP;
* validar DTOs;
* retornar respostas HTTP;
* encaminhar operações para os serviços.

### Service

Responsável por:

* regras de negócio;
* cálculos;
* controle de estoque;
* transações;
* tratamento das operações de venda.

### Repository

Responsável pela comunicação com o banco de dados através do Spring Data JPA.

### DTO

Responsável pela entrada e saída de dados da API, evitando exposição direta das entidades.

### Exception Handler

Responsável pela padronização das respostas de erro.

---

# 20. Stack Tecnológica

## Backend

* Java 17;
* Spring Boot 3.2.5;
* Spring Web;
* Spring Security;
* JWT (JJWT 0.11.5);
* Spring Data JPA;
* Hibernate;
* Bean Validation (Jakarta Validation);
* Lombok;
* Maven.

## Banco de Dados

### Desenvolvimento

**PostgreSQL**

Utilizado para:

* desenvolvimento local;
* persistência durante a execução da aplicação.

### Testes automatizados

**H2 Database**

Banco em memória isolado do profile de desenvolvimento.

### Produção

**PostgreSQL**

Endereço e credenciais fornecidos por variáveis de ambiente.

---

# 21. Configuração por Profiles

O sistema deve possuir configurações específicas por ambiente.

### Profile `dev`

```text
Banco: PostgreSQL
Objetivo: desenvolvimento local
```

### Profile `test`

```text
Banco: H2 em memória
Objetivo: testes automatizados isolados
```

### Profile `prod`

```text
Banco: PostgreSQL
Objetivo: produção
```

Credenciais e informações sensíveis não devem ser armazenadas diretamente no código-fonte.

---

# 22. Requisitos Não Funcionais

## RNF01 — API REST

A aplicação deve disponibilizar seus recursos através de uma API REST utilizando JSON.

---

## RNF02 — Segurança

A API deve:

* utilizar JWT;
* armazenar senhas com BCrypt;
* evitar armazenamento de senhas em texto puro;
* proteger endpoints privados;
* utilizar autorização baseada em perfil;
* não expor informações sensíveis em mensagens de erro.

---

## RNF03 — Validação

Dados recebidos pela API devem ser validados utilizando Bean Validation (Jakarta Validation).

Anotações utilizadas no projeto:

```text
@NotBlank   — campos de texto obrigatórios
@NotNull    — campos de objeto obrigatórios
@Email      — validação de formato de e-mail
@Pattern    — validação de CPF/CNPJ (11 ou 14 dígitos numéricos)
@Min        — valor mínimo numérico
@NotEmpty   — lista não pode ser vazia
@Valid      — validação em cascata de objetos internos
```

---

## RNF04 — Precisão Financeira

Valores monetários devem utilizar `BigDecimal`.

---

## RNF05 — Manutenibilidade

O código deve seguir princípios de:

* Clean Code;
* SOLID;
* baixo acoplamento;
* alta coesão;
* separação de responsabilidades;
* DTOs;
* tratamento centralizado de exceções.

---

## RNF06 — Documentação

OpenAPI/Swagger é um requisito futuro. A dependência Springdoc não está configurada no `pom.xml` atual.

A documentação deve apresentar:

* endpoints;
* parâmetros;
* corpos de requisição;
* respostas;
* códigos HTTP;
* modelos utilizados.

Endpoint esperado:

```text
/swagger-ui.html
```

---

## RNF07 — Observabilidade

A aplicação deve registrar informações suficientes para investigação de erros, sem registrar:

* senhas;
* tokens JWT completos;
* informações sensíveis desnecessárias.

---

# 23. Backlog do MVP

| ID   | Módulo       | História                            | Prioridade | Estado verificado |
| ---- | ------------ | ----------------------------------- | ---------- | ----------------- |
| US01 | Auth         | Realizar login                      | Must       | Implementado (JWT e Google OIDC) |
| US02 | Auth         | Controlar permissões por perfil     | Must       | Implementado |
| US03 | Produtos     | Gerenciar produtos                  | Must       | Implementado |
| US04 | Clientes     | Gerenciar clientes                  | Must       | Parcial: criar e consultar |
| US05 | Estoque      | Consultar estoque                   | Must       | Implementado via itens |
| US06 | Estoque      | Atualizar estoque                   | Must       | Implementado via atualização de item e vendas |
| US07 | Vendas       | Registrar venda                     | Must       | Implementado |
| US08 | Vendas       | Validar estoque                     | Must       | Implementado |
| US09 | Vendas       | Cancelar venda                      | Must       | Implementado |
| US10 | Vendas       | Restaurar estoque após cancelamento | Must       | Implementado |
| US11 | Recibos      | Gerar recibo                        | Should     | Implementado como texto simples |
| US12 | Financeiro   | Consultar fluxo de caixa            | Must       | Planejado; existe relatório de faturamento, não fluxo de caixa |
| US13 | MEI          | Consultar faturamento               | Must       | Implementado |
| US14 | Segurança    | Tratar JWT expirado                 | Must       | Implementado pelo validador; sem teste específico |
| US15 | Erros        | Padronizar respostas de exceção     | Must       | Parcial: validação e regra de negócio |
| US16 | Concorrência | Detectar conflitos de atualização   | Must       | Parcial: `@Version`, sem resposta 409 específica |

---

# 24. Critérios de Pronto do MVP

O MVP será considerado concluído quando:

* [x] autenticação estiver funcionando;
* [x] autorização por perfil estiver funcionando;
* [x] CRUD de produtos estiver funcionando;
* [ ] CRUD completo de clientes estiver funcionando;
* [x] estoque estiver sendo controlado;
* [x] vendas estiverem sendo registradas;
* [x] estoque estiver sendo baixado automaticamente;
* [x] estoque insuficiente estiver sendo bloqueado;
* [x] cancelamento estiver funcionando;
* [x] estoque estiver sendo restaurado;
* [x] recibos estiverem disponíveis;
* [ ] fluxo de caixa estiver funcionando;
* [x] validações Bean Validation estiverem funcionando;
* [ ] tratamento global de exceções cobrir todos os tipos de erro previstos;
* [x] JWT estiver sendo validado;
* [x] permissões estiverem sendo aplicadas;
* [ ] documentação Swagger estiver disponível;
* [x] testes das principais regras de negócio estiverem executados.

---

# 25. Métricas de Sucesso

## KPI01 — Performance

O endpoint de registro de venda deve responder em até **500 ms em condições normais de teste**, considerando ambiente controlado e uma venda contendo uma quantidade previamente definida de itens.

---

## KPI02 — Integridade do Estoque

Nenhuma operação válida deve resultar em estoque negativo.

---

## KPI03 — Segurança

100% dos endpoints protegidos devem exigir autenticação.

Endpoints acessados por usuários sem a permissão necessária devem retornar:

```http
403 Forbidden
```

---

## KPI04 — Validação

100% dos campos definidos como obrigatórios devem ser validados antes do processamento da regra de negócio.

---

# 26. Estratégia de Testes

O sistema deve possuir testes para:

## Testes de Validação

* nome vazio;
* preço negativo;
* custo negativo;
* estoque negativo;
* quantidade de venda igual a zero;
* quantidade nula.

## Testes de Regra de Negócio

* venda com estoque suficiente;
* venda com estoque insuficiente;
* cancelamento de venda;
* cancelamento duplicado;
* restauração do estoque.

## Testes de Segurança

* login válido;
* login inválido;
* JWT expirado;
* endpoint sem autenticação;
* acesso com perfil incorreto.

## Testes de Concorrência

* duas alterações simultâneas no mesmo produto;
* duas vendas simultâneas do último item;
* tratamento do conflito utilizando `@Version`.

---

# 27. Endpoints Implementados

| Método   | Endpoint                          | Descrição                          | Acesso            |
| -------- | --------------------------------- | ---------------------------------- | ----------------- |
| `POST`   | `/api/auth/login`                 | Realizar login (e-mail + senha)    | Público           |
| `POST`   | `/api/auth/registrar`             | Cadastrar novo usuário             | Público           |
| `GET`    | `/api/itens`                      | Listar produtos ativos             | MEI / Vendedor    |
| `GET`    | `/api/itens/{id}`                 | Buscar produto por ID              | MEI / Vendedor    |
| `POST`   | `/api/itens`                      | Cadastrar produto                  | MEI               |
| `PUT`    | `/api/itens/{id}`                 | Atualizar produto                  | MEI               |
| `DELETE` | `/api/itens/{id}`                 | Desativar produto (soft-delete)    | MEI               |
| `GET`    | `/api/clientes`                   | Listar clientes                    | MEI / Vendedor    |
| `GET`    | `/api/clientes/{id}`              | Buscar cliente por ID              | MEI / Vendedor    |
| `POST`   | `/api/clientes`                   | Cadastrar cliente                  | MEI / Vendedor    |
| `POST`   | `/api/vendas`                     | Registrar venda                    | MEI / Vendedor    |
| `GET`    | `/api/vendas`                     | Listar todas as vendas             | MEI               |
| `PUT`    | `/api/vendas/{id}/cancelar`       | Cancelar venda                     | MEI               |
| `GET`    | `/api/vendas/{id}/recibo`         | Emitir recibo (text/plain)         | MEI / Vendedor    |
| `GET`    | `/api/vendas/faturamento?ano=&mes=` | Relatório de faturamento MEI     | MEI               |

---

# 28. Modelagem do Sistema

## 28.1. Diagrama de Casos de Uso

```mermaid
flowchart LR
    MEI(["👤 MEI / Dono"])
    VEND(["👤 Vendedor"])

    UC_Login("Fazer Login")
    UC_Itens("Gerenciar Produtos")
    UC_Clientes("Gerenciar Clientes")
    UC_Estoque("Consultar Estoque")
    UC_Venda("Registrar Venda")
    UC_Cancelar("Cancelar Venda")
    UC_Recibo("Emitir Recibo")
    UC_Faturamento("Consultar Faturamento")
    UC_Usuarios("Gerenciar Usuários")

    VEND --> UC_Login
    VEND --> UC_Clientes
    VEND --> UC_Estoque
    VEND --> UC_Venda
    VEND --> UC_Recibo

    MEI --> UC_Login
    MEI --> UC_Itens
    MEI --> UC_Clientes
    MEI --> UC_Estoque
    MEI --> UC_Venda
    MEI --> UC_Cancelar
    MEI --> UC_Recibo
    MEI --> UC_Faturamento
    MEI --> UC_Usuarios
```

---

# 29. Diagrama de Classes

```mermaid
classDiagram

    class Usuario {
        +Long id
        +String nome
        +String email
        +String senha (BCrypt)
        +Role role
    }

    class Cliente {
        +Long id
        +String nome
        +String cpfCnpj
        +String telefone
        +String email
    }

    class Item {
        +Long id
        +String nome
        +String sku
        +BigDecimal precoVenda
        +BigDecimal custo
        +Integer qtdEstoque
        +Boolean ativo
        +Long version
    }

    class Venda {
        +Long id
        +LocalDateTime dataHora
        +BigDecimal valorTotal
        +String status
    }

    class ItemVenda {
        +Long id
        +Integer quantidade
        +BigDecimal precoVendido
        +BigDecimal custoNoMomentoDaVenda
        +BigDecimal subTotal
    }

    class Role {
        <<enumeration>>
        ROLE_MEI
        ROLE_VENDEDOR
    }

    class StatusVenda {
        <<enumeration>>
        REALIZADA
        CANCELADA
    }

    Usuario "1" --> "*" Venda : registra
    Cliente "0..1" --> "*" Venda : realiza
    Venda "1" *-- "*" ItemVenda : possui
    ItemVenda "*" --> "1" Item : referencia
    Usuario --> Role
    Venda --> StatusVenda
```

---

## 30. Considerações sobre Persistência

As entidades financeiras utilizam `BigDecimal` para todos os valores monetários:

```java
private BigDecimal precoVenda;
private BigDecimal custo;
private BigDecimal valorTotal;
private BigDecimal precoVendido;
private BigDecimal custoNoMomentoDaVenda;
private BigDecimal subTotal;
```

Para controle de concorrência otimista na entidade `Item`:

```java
@Version
private Long version;
```

Soft-delete na entidade `Item`:

```java
@Column(nullable = false)
private Boolean ativo = true;
```

Datas utilizam `LocalDateTime`:

```java
private LocalDateTime dataHora = LocalDateTime.now();
```

O status da venda é armazenado como `String` (não enum) para facilitar serialização:

```java
private String status; // "REALIZADA" ou "CANCELADA"
```

O script de criação do banco de dados está disponível em `Docs/banco-de-dados.sql`.

---

# 31. Segurança

A autenticação será realizada através de JWT.

Fluxo simplificado:

```text
Usuário
   │
   │ e-mail + senha
   ▼
POST /api/auth/login
   │
   ▼
Validação das credenciais
   │
   ▼
Geração do JWT
   │
   ▼
Cliente recebe token
   │
   ▼
Requisições protegidas
   │
   ▼
Spring Security
   │
   ├── Token válido?
   │
   ├── Token expirado?
   │
   └── Usuário possui permissão?
   │
   ▼
Controller
```

---

# 32. Documentação da API

A API deverá disponibilizar documentação através do OpenAPI/Swagger.

A documentação deve permitir:

* visualizar endpoints;
* visualizar DTOs;
* consultar parâmetros;
* visualizar códigos de resposta;
* testar endpoints;
* informar token JWT para chamadas autenticadas.

Endpoint esperado:

```text
/swagger-ui.html
```

---

# 33. Riscos do Projeto

| Risco                        | Impacto | Mitigação                                   |
| ---------------------------- | ------- | ------------------------------------------- |
| Concorrência no estoque      | Alto    | `@Version` e tratamento de conflito         |
| Dados financeiros imprecisos | Alto    | Utilização de `BigDecimal`                  |
| Acesso indevido              | Alto    | Spring Security + JWT + RBAC                |
| Dados inválidos              | Médio   | Bean Validation                             |
| Falhas parciais em vendas    | Alto    | Transações                                  |
| Alteração de regras legais   | Médio   | Parâmetros configuráveis                    |
| Perda de histórico           | Alto    | Não excluir registros importantes de vendas |

---

# 34. Evolução do Produto

O sistema foi projetado para permitir evolução gradual.

## Fase 1 — MVP

```text
Autenticação
     ↓
Produtos
     ↓
Estoque
     ↓
Clientes
     ↓
Vendas
     ↓
Recibos
     ↓
Financeiro básico
```

## Fase 2

```text
MVP
 ↓
Notas Fiscais
 ↓
Fornecedores
 ↓
Logística
 ↓
Contas a Pagar/Receber
```

## Fase 3

```text
Sistema completo
 ↓
Dashboard
 ↓
Aplicativo Mobile
 ↓
Integrações externas
 ↓
Relatórios avançados
```

---

# 35. Conclusão

O **Sistema MEI** foi projetado como uma API RESTful modular e segura para atender às principais necessidades operacionais de um pequeno negócio.

O MVP concentra-se nas funcionalidades essenciais de:

* autenticação;
* autorização;
* gerenciamento de produtos;
* controle de estoque;
* gerenciamento de clientes;
* registro de vendas;
* cancelamento;
* emissão de recibos;
* fluxo de caixa;
* controle básico de faturamento.

A utilização de **Spring Boot, Spring Security, JWT, Spring Data JPA, Bean Validation e banco de dados relacional** fornece uma base adequada para a implementação de uma aplicação organizada e extensível.

A separação entre **Controller, Service, Repository, DTOs e tratamento global de exceções** contribui para a manutenibilidade do código e permite que novas funcionalidades sejam adicionadas sem comprometer as regras existentes.

Além disso, o controle de concorrência, o uso de `BigDecimal` para valores monetários, as validações de entrada e o tratamento padronizado de erros tornam o sistema mais consistente e preparado para cenários reais de utilização.

O projeto poderá evoluir posteriormente para uma aplicação completa, incorporando recursos fiscais, financeiros, logísticos, dashboards e aplicações mobile.
