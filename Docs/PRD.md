# Documento de Requisitos do Produto (PRD) — Sistema MEI

**Nome do Produto:** Sistema MEI
**Tipo:** API RESTful para gestão simplificada de pequenos negócios
**Status do Projeto:** `MVP CONCLUÍDO`
**Versão:** `1.1.0`
**Data da Última Atualização:** Setembro de 2026
**Tecnologias Base:** Java 17, Spring Boot 3, Spring Security, JWT, Spring Data JPA e PostgreSQL. H2 é reservado aos testes automatizados.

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

## 5.1. MVP — Fase 1

O MVP contempla as seguintes funcionalidades:

### Segurança

* autenticação por e-mail e senha;
* geração de token JWT;
* autenticação stateless;
* controle de acesso baseado em perfil;
* armazenamento seguro de senhas utilizando hash BCrypt.

### Cadastros

* gerenciamento de usuários;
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
| --------------------------- | :-: | :------: |
| Login                       |  ✅  |     ✅    |
| Gerenciar produtos          |  ✅  |     ❌    |
| Alterar estoque manualmente |  ✅  |     ❌    |
| Cadastrar clientes          |  ✅  |     ✅    |
| Consultar estoque           |  ✅  |     ✅    |
| Registrar venda             |  ✅  |     ✅    |
| Cancelar venda              |  ✅  |     ❌    |
| Emitir recibo               |  ✅  |     ✅    |
| Consultar fluxo de caixa    |  ✅  |     ❌    |
| Consultar faturamento       |  ✅  |     ❌    |
| Gerenciar usuários          |  ✅  |     ❌    |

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

O MEI deve poder cadastrar, consultar, atualizar e excluir produtos.

### Dados mínimos

* ID;
* nome;
* SKU;
* preço de venda;
* custo;
* quantidade em estoque;
* versão para controle de concorrência.

### Critérios de Aceite

1. Nome não pode ser vazio.
2. SKU deve ser único.
3. Preço deve ser maior que zero.
4. Custo não pode ser negativo.
5. Quantidade em estoque não pode ser negativa.
6. Vendedores não podem alterar dados do produto.
7. Produtos utilizados em vendas não devem ser excluídos de maneira que comprometa o histórico.

---

# 9. RF04 — Gerenciamento de Clientes

O sistema deve permitir o cadastro e consulta de clientes.

### Dados

* ID;
* nome;
* CPF ou CNPJ;
* telefone.

### Critérios de Aceite

1. Nome deve ser obrigatório.
2. CPF deve possuir formato válido quando informado.
3. CNPJ deve possuir formato válido quando informado.
4. CPF/CNPJ deve ser único quando utilizado como identificador.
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

* cliente;
* vendedor;
* data e hora;
* itens;
* quantidade;
* preço unitário;
* subtotal;
* valor total;
* status.

### Critérios de Aceite

1. A venda deve possuir pelo menos um item.
2. A quantidade de cada item deve ser maior ou igual a `1`.
3. O produto deve existir.
4. O estoque deve ser suficiente.
5. O subtotal deve ser calculado automaticamente.
6. O valor total deve ser calculado automaticamente.
7. O preço utilizado na venda deve ser armazenado no momento da operação.
8. O estoque deve ser atualizado dentro da mesma transação da venda.
9. Uma venda concluída deve possuir status `CONCLUIDA`.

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
* Spring Boot 3;
* Spring Web;
* Spring Security;
* JWT;
* Spring Data JPA;
* Bean Validation;
* Hibernate Validator;
* Springdoc OpenAPI;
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

Dados recebidos pela API devem ser validados utilizando Bean Validation.

Exemplos:

```text
@NotBlank
@NotNull
@Positive
@PositiveOrZero
@Min
@Valid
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

A API deve possuir documentação OpenAPI/Swagger.

A documentação deve apresentar:

* endpoints;
* parâmetros;
* corpos de requisição;
* respostas;
* códigos HTTP;
* modelos utilizados.

---

## RNF07 — Observabilidade

A aplicação deve registrar informações suficientes para investigação de erros, sem registrar:

* senhas;
* tokens JWT completos;
* informações sensíveis desnecessárias.

---

# 23. Backlog do MVP

| ID   | Módulo       | História                            | Prioridade | Status    |
| ---- | ------------ | ----------------------------------- | ---------- | --------- |
| US01 | Auth         | Realizar login                      | Must       | Concluído |
| US02 | Auth         | Controlar permissões por perfil     | Must       | Concluído |
| US03 | Produtos     | Gerenciar produtos                  | Must       | Concluído |
| US04 | Clientes     | Gerenciar clientes                  | Must       | Concluído |
| US05 | Estoque      | Consultar estoque                   | Must       | Concluído |
| US06 | Estoque      | Atualizar estoque                   | Must       | Concluído |
| US07 | Vendas       | Registrar venda                     | Must       | Concluído |
| US08 | Vendas       | Validar estoque                     | Must       | Concluído |
| US09 | Vendas       | Cancelar venda                      | Must       | Concluído |
| US10 | Vendas       | Restaurar estoque após cancelamento | Must       | Concluído |
| US11 | Recibos      | Gerar recibo                        | Should     | Concluído |
| US12 | Financeiro   | Consultar fluxo de caixa            | Must       | Concluído |
| US13 | MEI          | Consultar faturamento               | Must       | Concluído |
| US14 | Segurança    | Tratar JWT expirado                 | Must       | Concluído |
| US15 | Erros        | Padronizar respostas de exceção     | Must       | Concluído |
| US16 | Concorrência | Detectar conflitos de atualização   | Must       | Concluído |

---

# 24. Critérios de Pronto do MVP

O MVP será considerado concluído quando:

* [x] autenticação estiver funcionando;
* [x] autorização por perfil estiver funcionando;
* [x] CRUD de produtos estiver funcionando;
* [x] CRUD de clientes estiver funcionando;
* [x] estoque estiver sendo controlado;
* [x] vendas estiverem sendo registradas;
* [x] estoque estiver sendo baixado automaticamente;
* [x] estoque insuficiente estiver sendo bloqueado;
* [x] cancelamento estiver funcionando;
* [x] estoque estiver sendo restaurado;
* [x] recibos estiverem disponíveis;
* [x] fluxo de caixa estiver funcionando;
* [x] validações Bean Validation estiverem funcionando;
* [x] tratamento global de exceções estiver funcionando;
* [x] JWT estiver sendo validado;
* [x] permissões estiverem sendo aplicadas;
* [x] documentação Swagger estiver disponível;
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

# 27. Endpoints Principais

| Método   | Endpoint                      | Descrição                | Acesso       |
| -------- | ----------------------------- | ------------------------ | ------------ |
| `POST`   | `/api/auth/login`             | Realizar login           | Público      |
| `GET`    | `/api/itens`                  | Listar produtos          | MEI/Vendedor |
| `POST`   | `/api/itens`                  | Criar produto            | MEI          |
| `PUT`    | `/api/itens/{id}`             | Atualizar produto        | MEI          |
| `DELETE` | `/api/itens/{id}`             | Excluir produto          | MEI          |
| `GET`    | `/api/clientes`               | Listar clientes          | MEI/Vendedor |
| `POST`   | `/api/clientes`               | Criar cliente            | MEI/Vendedor |
| `POST`   | `/api/vendas`                 | Registrar venda          | MEI/Vendedor |
| `GET`    | `/api/vendas`                 | Consultar vendas         | MEI/Vendedor |
| `PUT`    | `/api/vendas/{id}/cancelar`   | Cancelar venda           | MEI          |
| `GET`    | `/api/vendas/{id}/recibo`     | Obter recibo             | MEI/Vendedor |
| `GET`    | `/api/financeiro/fluxo-caixa` | Consultar fluxo de caixa | MEI          |
| `GET`    | `/api/mei/faturamento`        | Consultar faturamento    | MEI          |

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
    UC_Fluxo("Visualizar Fluxo de Caixa")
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
    MEI --> UC_Fluxo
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
        +String senhaHash
        +Perfil perfil
    }

    class Cliente {
        +Long id
        +String nome
        +String cpfCnpj
        +String telefone
    }

    class Item {
        +Long id
        +String nome
        +String sku
        +BigDecimal precoVenda
        +BigDecimal custo
        +Integer qtdEstoque
        +Long version
    }

    class Venda {
        +Long id
        +LocalDateTime dataHora
        +BigDecimal valorTotal
        +StatusVenda status
        +calcularTotal()
        +cancelar()
    }

    class ItemVenda {
        +Long id
        +Integer quantidade
        +BigDecimal precoUnitario
        +BigDecimal subtotal
    }

    class Perfil {
        <<enumeration>>
        MEI
        VENDEDOR
    }

    class StatusVenda {
        <<enumeration>>
        CONCLUIDA
        CANCELADA
    }

    Usuario "1" --> "*" Venda : registra
    Cliente "0..1" --> "*" Venda : realiza
    Venda "1" *-- "*" ItemVenda : possui
    ItemVenda "*" --> "1" Item : referencia
    Usuario --> Perfil
    Venda --> StatusVenda
```

---

# 30. Considerações sobre Persistência

As entidades financeiras devem utilizar tipos adequados para valores monetários.

Exemplo:

```java
private BigDecimal precoVenda;
private BigDecimal custo;
private BigDecimal valorTotal;
```

Para controle de concorrência:

```java
@Version
private Long version;
```

Datas devem utilizar tipos modernos da API `java.time`, como:

```java
LocalDateTime
```

ou, quando houver necessidade de representar explicitamente o fuso horário:

```java
OffsetDateTime
```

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
