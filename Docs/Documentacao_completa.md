# 🚀 Documentação Mestre — Sistema MEI

> **Documento legado, não atualizado para o estado atual do código.** Consulte [Docs/README.md](README.md) e os guias atuais antes de usar informações sobre endpoints, segurança, validações ou testes. Esta cópia foi preservada como referência histórica.

> Repositório para o projeto em Java, utilizando Frameworks e Spring Boot para as disciplinas de **Sistemas Corporativos** e **Sistemas Web**.

**Status:** `MVP CONCLUÍDO`
**Versão da documentação:** `2.1`
**Tecnologias principais:** Java 17, Spring Boot 3.2.5, Spring Security, JWT (JJWT 0.11.5), Spring Data JPA, Hibernate, Bean Validation, Lombok e PostgreSQL. H2 é utilizado somente nos testes automatizados.

---

# 📑 Sumário

1. [Visão Geral do Projeto](#1-visão-geral-do-projeto)
2. [Objetivos](#2-objetivos)
3. [Funcionalidades do MVP](#3-funcionalidades-do-mvp)
4. [Perfis de Usuário e RBAC](#4-perfis-de-usuário-e-rbac)
5. [Backlog do Produto](#5-backlog-do-produto)
6. [Regras de Negócio e Segurança](#6-regras-de-negócio-e-segurança)
7. [Stack Tecnológica](#7-stack-tecnológica)
8. [Arquitetura do Sistema](#8-arquitetura-do-sistema)
9. [Diagrama de Casos de Uso](#9-diagrama-de-casos-de-uso)
10. [Diagrama de Classes](#10-diagrama-de-classes)
11. [Arquitetura de Pacotes](#11-arquitetura-de-pacotes)
12. [Camada Security e Config](#12-camada-security-e-config)
13. [Camada Controller](#13-camada-controller)
14. [Camada DTO](#14-camada-dto)
15. [Camada Model](#15-camada-model)
16. [Camada Service](#16-camada-service)
17. [Camada Repository](#17-camada-repository)
18. [Camada Exception](#18-camada-exception)
19. [Fluxo de Autenticação JWT](#19-fluxo-de-autenticação-jwt)
20. [Fluxo de Registro de Venda](#20-fluxo-de-registro-de-venda)
21. [Fluxo de Cancelamento](#21-fluxo-de-cancelamento)
22. [Principais Endpoints](#22-principais-endpoints)
23. [Banco de Dados](#23-banco-de-dados)
24. [Tratamento de Erros](#24-tratamento-de-erros)
25. [Relatório de Testes](#25-relatório-de-testes)
26. [Próximas Evoluções](#26-próximas-evoluções)

---

# 1. Visão Geral do Projeto

O **Sistema MEI** é uma solução de gestão empresarial voltada para o **Microempreendedor Individual (MEI)**, desenvolvida como uma API RESTful utilizando Java e Spring Boot.

O sistema tem como objetivo centralizar e simplificar operações relacionadas a:

* controle de produtos e estoque;
* cadastro de clientes;
* registro de vendas;
* frente de caixa (PDV);
* controle de faturamento;
* autenticação e autorização de usuários;
* aplicação de regras de negócio;
* validação de dados;
* tratamento padronizado de erros.

A aplicação utiliza uma arquitetura organizada em camadas, separando responsabilidades entre segurança, controllers, DTOs, modelos, serviços, repositories e tratamento de exceções.

---

# 2. Objetivos

## 2.1. Objetivo Geral

Desenvolver uma API RESTful capaz de auxiliar pequenos negócios na organização de suas operações comerciais, fornecendo controle sobre produtos, estoque, clientes e vendas.

## 2.2. Objetivos Específicos

O sistema busca:

* fornecer autenticação segura;
* controlar permissões por perfil de usuário;
* permitir o cadastro de produtos;
* controlar quantidades em estoque;
* cadastrar e consultar clientes;
* registrar vendas;
* calcular automaticamente os valores das vendas;
* impedir vendas sem estoque suficiente;
* permitir o cancelamento de vendas;
* restaurar automaticamente o estoque após cancelamentos;
* acompanhar o faturamento do MEI;
* validar os dados recebidos pela API;
* fornecer respostas de erro padronizadas;
* manter uma arquitetura organizada e extensível.

---

# 3. Funcionalidades do MVP

O MVP contempla as seguintes funcionalidades.

## 3.1. Autenticação e Segurança

* Spring Security;
* autenticação utilizando JWT;
* senhas protegidas por BCrypt;
* controle de acesso baseado em funções (RBAC);
* proteção dos endpoints da API.

## 3.2. Gestão de Clientes

* cadastro de clientes;
* consulta de clientes;
* atualização de clientes;
* validação de CPF/CNPJ;
* validação de e-mail.

## 3.3. Gestão de Itens e Estoque

* cadastro de produtos/itens;
* consulta de produtos;
* atualização de produtos;
* controle de quantidade em estoque;
* validação dos valores recebidos;
* controle de concorrência através de `@Version`.

## 3.4. Frente de Caixa — PDV

* registro de vendas;
* associação de itens à venda;
* cálculo dos subtotais;
* cálculo do valor total;
* baixa automática do estoque;
* validação de estoque disponível.

## 3.5. Cancelamento de Venda

* alteração do status da venda para `CANCELADA`;
* restauração automática das quantidades no estoque;
* prevenção de cancelamentos indevidos.

## 3.6. Controle de Faturamento

* acompanhamento do faturamento;
* consulta do faturamento acumulado;
* controle do teto de faturamento do MEI.

## 3.7. Tratamento de Exceções

O sistema possui tratamento centralizado de exceções utilizando `@RestControllerAdvice`.

São tratados, entre outros:

* erros de validação;
* regras de negócio;
* recursos não encontrados;
* falhas de autenticação e autorização.

---

# 4. Perfis de Usuário e RBAC

O sistema utiliza **Role-Based Access Control (RBAC)** para controlar o acesso às funcionalidades.

---

## 4.1. MEI / Dono

**Role:** `ROLE_MEI`

O perfil MEI possui acesso administrativo ao sistema.

Entre suas responsabilidades estão:

* gerenciamento de usuários e permissões;
* gerenciamento de produtos;
* gerenciamento de estoque;
* gerenciamento de clientes;
* consulta de faturamento;
* registro de vendas;
* cancelamento de vendas;
* ajustes relacionados ao estoque.

---

## 4.2. Vendedor

**Role:** `ROLE_VENDEDOR`

O vendedor possui acesso voltado às operações de atendimento e frente de caixa.

Pode realizar:

* autenticação;
* cadastro e consulta de clientes;
* consulta de estoque;
* registro de vendas.

O vendedor não possui acesso às operações administrativas destinadas ao MEI.

---

## 4.3. Matriz de Permissões

| Funcionalidade        | MEI | Vendedor |
| --------------------- | :-: | :------: |
| Login                 |  ✅  |     ✅    |
| Gerenciar produtos    |  ✅  |     ❌    |
| Alterar estoque       |  ✅  |     ❌    |
| Consultar estoque     |  ✅  |     ✅    |
| Gerenciar clientes    |  ✅  |     ✅    |
| Registrar vendas      |  ✅  |     ✅    |
| Cancelar vendas       |  ✅  |     ❌    |
| Consultar faturamento |  ✅  |     ❌    |
| Gerenciar usuários    |  ✅  |     ❌    |

---

# 5. Backlog do Produto

| ID       | Módulo    | História de Usuário                |    Status   | Prioridade |
| -------- | --------- | ---------------------------------- | :---------: | :--------: |
| **US01** | Auth      | Login no Sistema utilizando JWT    | ✅ Concluído |    Must    |
| **US02** | Cadastros | Gerenciar Itens / Produtos         | ✅ Concluído |    Must    |
| **US03** | Cadastros | Gerenciar Clientes                 | ✅ Concluído |    Must    |
| **US04** | Vendas    | Registrar Venda / PDV              | ✅ Concluído |    Must    |
| **US05** | Vendas    | Cancelar Venda / Estorno           | ✅ Concluído |   Should   |
| **US06** | Finanças  | Controle do Teto MEI / Faturamento | ✅ Concluído |    Must    |
| **US07** | Estoque   | Consultar Saldo e Baixa Automática | ✅ Concluído |    Must    |

---

# 6. Regras de Negócio e Segurança

## RN01 — Autenticação JWT

Os endpoints protegidos da API exigem autenticação através do cabeçalho:

```http
Authorization: Bearer <token>
```

Requisições sem autenticação válida devem ser rejeitadas.

---

## RN02 — Controle de Acesso

As operações devem respeitar o perfil do usuário autenticado.

Um usuário autenticado que não possua a permissão necessária deve receber resposta de autorização inadequada.

---

## RN03 — Controle de Concorrência

O estoque utiliza controle de concorrência otimista através de:

```java
@Version
private Long version;
```

Esse mecanismo permite detectar alterações concorrentes no mesmo registro.

---

## RN04 — Cancelamento e Estorno

O endpoint:

```http
PUT /api/vendas/{id}/cancelar
```

deve:

1. localizar a venda;
2. verificar seu estado;
3. alterar seu status para `CANCELADA`;
4. restaurar as quantidades dos itens;
5. persistir as alterações.

---

## RN05 — Validação dos Dados

Os dados recebidos pela API são validados através de Bean Validation.

Entre as validações utilizadas estão:

* `@NotBlank`;
* `@NotNull`;
* `@Positive`;
* `@PositiveOrZero`;
* `@Min`;
* `@NotEmpty`;
* `@Valid`;
* `@Email`;
* `@CPF`;
* `@CNPJ`.

---

## RN06 — Estoque

O sistema não deve permitir que uma venda reduza o estoque para um valor inferior ao disponível.

Caso a quantidade solicitada seja superior ao estoque, a operação deve ser interrompida.

---

## RN07 — Quantidade de Venda

Cada item incluído em uma venda deve possuir quantidade mínima de `1`.

---

# 7. Stack Tecnológica

## 7.1. Backend

| Tecnologia        | Finalidade               |
| ----------------- | ------------------------ |
| Java 17           | Linguagem de programação |
| Spring Boot 3.2.5 | Framework principal      |
| Spring Web        | API REST                 |
| Spring Security   | Segurança                |
| JWT (JJWT 0.11.5) | Autenticação             |
| Spring Data JPA   | Persistência             |
| Hibernate         | ORM                      |
| Bean Validation   | Validação de dados       |
| Lombok            | Redução de boilerplate   |
| Maven             | Gerenciamento do projeto |

---

## 7.2. Banco de Dados

| Profile | Banco       | Finalidade                              |
| ------- | ----------- | --------------------------------------- |
| `dev`   | PostgreSQL  | Desenvolvimento local                   |
| `test`  | H2 Database | Testes automatizados em memória         |
| `prod`  | PostgreSQL  | Persistência configurada pelo ambiente  |

O script completo de criação do banco está disponível em `Docs/banco-de-dados.sql`.

Configuração padrão do perfil `dev`:

```
DB_URL      → jdbc:postgresql://localhost:5432/sistema_mei
DB_USERNAME → postgres
DB_PASSWORD → (vazio, configure via variável de ambiente se necessário)
```

---

# 8. Arquitetura do Sistema

A aplicação utiliza uma arquitetura organizada em camadas.

```text
                    ┌─────────────────────┐
                    │      Cliente        │
                    │ Web / Mobile / API  │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │    Security/JWT     │
                    │ Autenticação/RBAC   │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │     Controller      │
                    │      REST API       │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │       DTO           │
                    │ Validação de dados  │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │      Service        │
                    │ Regras de negócio  │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │     Repository      │
                    │ Spring Data JPA     │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │    Banco de Dados   │
                    │ PostgreSQL / H2(test)│
                    └─────────────────────┘
```

---

# 9. Diagrama de Casos de Uso

```mermaid
flowchart LR

    MEI(["👤 MEI / Dono"])
    VEND(["👤 Vendedor"])

    UC_Login("Fazer Login")
    UC_Itens("Gerenciar Itens / Estoque")
    UC_Clientes("Gerenciar Clientes")
    UC_Venda("Registrar Venda / PDV")
    UC_Cancelar("Cancelar Venda / Estorno")
    UC_Faturamento("Consultar Faturamento MEI")
    UC_Consulta("Consultar Saldo de Estoque")
    UC_Recibo("Emitir Recibo")

    VEND --> UC_Login
    VEND --> UC_Clientes
    VEND --> UC_Consulta
    VEND --> UC_Venda
    VEND --> UC_Recibo

    MEI --> UC_Login
    MEI --> UC_Itens
    MEI --> UC_Clientes
    MEI --> UC_Consulta
    MEI --> UC_Venda
    MEI --> UC_Cancelar
    MEI --> UC_Faturamento
    MEI --> UC_Recibo
```

---

# 10. Diagrama de Classes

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
        +abaterEstoque()
        +devolverEstoque()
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

    Usuario "1" -- "*" Venda : registra
    Cliente "0..1" -- "*" Venda : realiza
    Venda "1" *-- "*" ItemVenda : possui
    ItemVenda "*" -- "1" Item : referente
    Usuario --> Role
```

---

# 11. Arquitetura de Pacotes

A organização principal do projeto segue uma separação por responsabilidade:

```text
src/
└── main/
    └── java/
        └── br/
            └── edu/
                └── ifrn/
                    └── ...
                        ├── config/
                        ├── security/
                        ├── controller/
                        ├── dto/
                        ├── model/
                        ├── service/
                        ├── repository/
                        └── exception/
```

Cada pacote possui uma responsabilidade específica dentro da aplicação.

---

# 12. Camada Security e Config

## Responsabilidade

A camada de segurança é responsável por:

* autenticação;
* autorização;
* validação de JWT;
* configuração das rotas;
* controle de sessão;
* integração com o Spring Security.

---

## 12.1. `SecurityConfig`

Responsável por configurar o `SecurityFilterChain`.

Entre suas responsabilidades estão:

* liberar rotas públicas;
* proteger os endpoints da API;
* configurar as permissões por perfil;
* configurar a política de sessão;
* configurar o mecanismo de autenticação.

Rotas públicas incluem, conforme configuração do projeto:

```text
/api/auth/**
O console H2 permanece desabilitado e bloqueado fora do profile de testes.
Swagger
```

Os demais endpoints protegidos exigem autenticação.

---

## 12.2. `JwtTokenProvider` / `JwtUtil`

Responsável pela criação e validação dos tokens JWT.

Suas responsabilidades incluem:

* gerar tokens;
* validar assinatura;
* verificar expiração;
* extrair informações do token;
* disponibilizar os dados necessários para autenticação.

---

## 12.3. `JwtAuthenticationFilter`

Implementa o mecanismo de interceptação das requisições HTTP.

Fluxo:

1. receber a requisição;
2. verificar o cabeçalho `Authorization`;
3. extrair o token;
4. validar o JWT;
5. obter os dados do usuário;
6. registrar a autenticação no `SecurityContextHolder`.

---

## 12.4. `UserDetailsServiceImpl`

Implementa `UserDetailsService` do Spring Security.

Sua responsabilidade é localizar o usuário no banco de dados durante o processo de autenticação.

---

# 13. Camada Controller

A camada `controller` representa a entrada HTTP da aplicação.

Responsabilidades:

* receber requisições;
* receber DTOs;
* executar validação;
* encaminhar operações para os services;
* devolver respostas HTTP.

---

## 13.1. `AuthController`

Endpoints relacionados à autenticação.

### Login

```http
POST /api/auth/login
```

Responsável por:

* receber credenciais (e-mail + senha);
* autenticar o usuário;
* retornar JWT.

### Registro

```http
POST /api/auth/registrar
```

Responsável pelo cadastro de novos usuários (nome, e-mail e senha). Retorna JWT imediatamente após o registro.

---

## 13.2. `ClienteController`

Endpoints:

```http
POST /api/clientes
GET  /api/clientes
GET  /api/clientes/{id}
```

Acesso: `ROLE_MEI` e `ROLE_VENDEDOR` para todos os endpoints.

> O endpoint `PUT /api/clientes/{id}` está documentado na arquitetura mas não está implementado no controller atual.

---

## 13.3. `ItemController`

Endpoints:

```http
POST   /api/itens
GET    /api/itens
GET    /api/itens/{id}
PUT    /api/itens/{id}
DELETE /api/itens/{id}
```

`POST` e `PUT` e `DELETE` exigem `ROLE_MEI`. `GET` aceita `ROLE_MEI` e `ROLE_VENDEDOR`.

O `DELETE` realiza **soft-delete**: define o campo `ativo = false` no item, preservando o histórico de vendas. O item deixa de aparecer nas listagens.

---

## 13.4. `VendaController`

Endpoints:

```http
POST /api/vendas
GET  /api/vendas
PUT  /api/vendas/{id}/cancelar
GET  /api/vendas/faturamento?ano=&mes=
GET  /api/vendas/{id}/recibo
```

`POST /api/vendas` — acesso: `ROLE_MEI` e `ROLE_VENDEDOR`.
`GET /api/vendas` — acesso exclusivo: `ROLE_MEI`.
`PUT /api/vendas/{id}/cancelar` — acesso exclusivo: `ROLE_MEI`.
`GET /api/vendas/faturamento` — acesso exclusivo: `ROLE_MEI`. Parâmetro `ano` obrigatório, `mes` opcional.
`GET /api/vendas/{id}/recibo` — acesso: `ROLE_MEI` e `ROLE_VENDEDOR`. Retorna `text/plain`.

---

# 14. Camada DTO

DTO significa **Data Transfer Object**.

Os DTOs são utilizados para controlar os dados que entram e saem da API, evitando a exposição direta das entidades persistidas.

---

## 14.1. `ClienteRequestDTO`

Responsável pelos dados recebidos durante o cadastro de clientes.

Validações:

```java
@NotBlank                                          // nome
@NotBlank @Pattern(regexp = "^(\\d{11}|\\d{14})$") // cpfCnpj: 11 dígitos (CPF) ou 14 dígitos (CNPJ), sem formatação
String telefone  // opcional
String email     // opcional
```

---

## 14.2. `ClienteResponseDTO`

Responsável por representar os dados devolvidos pela API.

Seu objetivo é evitar exposição desnecessária de atributos internos.

---

## 14.3. `ItemRequestDTO`

Responsável pelos dados de entrada de produtos.

Validações:

```java
@NotBlank                      // nome
@NotBlank                      // sku (obrigatório e único)
@NotNull @Min(0) BigDecimal    // precoVenda (≥ 0)
@NotNull @Min(0) BigDecimal    // custo (≥ 0)
@NotNull @Min(0) Integer       // qtdEstoque (≥ 0)
```

---

## 14.4. `ItemResponseDTO`

Representa o produto retornado pela API.

Pode conter informações como:

* ID;
* nome;
* SKU;
* preço;
* custo;
* saldo de estoque.

---

## 14.5. `VendaRequestDTO`

Representa os dados necessários para registrar uma venda.

```java
Long clienteId    // opcional — venda de balcão sem identificação é permitida

@NotEmpty @Valid
List<ItemVendaRequestDTO> itens
```

---

## 14.6. `ItemVendaRequestDTO`

Representa cada item dentro de uma venda.

Validações:

```java
@NotNull Long itemId        // ID do produto
@Min(value = 1) Integer quantidade  // mínimo 1
```

---

## 14.7. `VendaResponseDTO`

Representa a venda retornada pela API.

Campos:

* `id`, `clienteId`, `nomeCliente`, `dataHora`, `valorTotal`, `status`, `List<ItemVendaResponseDTO> itens`.

Quando não há cliente associado, `nomeCliente` retorna `"Cliente não identificado"`.

## 14.8. `FaturamentoResponseDTO`

Transporta informações do relatório de faturamento:

* `ano`, `mes`, `faturamentoTotal`, `quantidadeVendas`, `ticketMedio`, `limiteAnualMEI`, `percentualAtingidoMEI`.

---

# 15. Camada Model

A camada `model` representa as entidades persistidas no banco de dados.

---

## 15.1. `Usuario`

Mapeia a tabela `tb_usuario`.

Campos:

* `Long id` (PK, auto-gerado)
* `String nome` — obrigatório
* `String email` — único, utilizado como credencial de login
* `String senha` — hash BCrypt
* `Role role` — enum `ROLE_MEI` ou `ROLE_VENDEDOR`, padrão `ROLE_VENDEDOR`

---

## 15.2. `Cliente`

Mapeia a tabela `tb_cliente`.

Campos: `id`, `nome` (obrigatório), `cpfCnpj` (único), `telefone` (opcional), `email` (opcional).

---

## 15.3. `Item`

Mapeia a tabela `tb_item`.

Campos: `id`, `nome`, `sku` (único), `precoVenda`, `custo`, `qtdEstoque`, `ativo` (soft-delete, padrão `true`), `version` (controle de concorrência otimista).

Métodos auxiliares: `abaterEstoque(Integer quantidade)` e `devolverEstoque(Integer quantidade)`.

---

## 15.4. `Venda`

Mapeia a tabela `tb_venda`.

Campos: `id`, `dataHora` (padrão `LocalDateTime.now()`), `valorTotal`, `status` (String).

O cliente é uma FK nullable (`@ManyToOne`): venda de balcão sem identificação é permitida.

O status é armazenado como `String`:

```text
"REALIZADA"
"CANCELADA"
```

---

## 15.5. `ItemVenda`

Representa o relacionamento entre uma venda e os produtos vendidos. Mapeia a tabela `tb_item_venda`.

Campos: `id`, `venda` (FK), `item` (FK), `quantidade`, `precoVendido`, `custoNoMomentoDaVenda`, `subTotal`.

O preço e o custo praticados no momento da venda são armazenados e nunca alterados — garantindo integridade do histórico mesmo que o produto seja atualizado depois (RN06).

---

# 16. Camada Service

A camada `service` concentra as regras de negócio.

Ela é responsável por:

* validar operações;
* executar cálculos;
* alterar estoque;
* controlar transações;
* coordenar repositories;
* aplicar regras de negócio.

---

## 16.1. `UsuarioService` / `AuthService`

Responsável por:

* cadastro de usuários;
* criptografia de senhas;
* validação das credenciais;
* geração do token JWT.

O `PasswordEncoder` é utilizado para proteger as senhas.

---

## 16.2. `ClienteService`

Responsável por:

* cadastrar clientes;
* consultar clientes;
* atualizar clientes;
* verificar documentos duplicados.

---

## 16.3. `ItemService`

Responsável pelo gerenciamento dos produtos e estoque.

Entre suas operações estão:

* cadastrar item;
* atualizar item;
* consultar itens;
* baixar estoque;
* restaurar estoque.

---

## 16.4. `VendaService`

É a principal camada de negócio do sistema.

### Validação de estoque

Antes da venda, o sistema verifica se:

```text
qtdEstoque >= quantidadeSolicitada
```

Caso contrário, a operação é interrompida com `RegraNegocioException`.

### Cálculo

O subtotal de cada item é calculado:

```text
subTotal = quantidade × precoVenda
```

O valor total é a soma de todos os subtotais.

### Cancelamento

No cancelamento:

1. a venda é localizada;
2. seu status é verificado — se já for `"CANCELADA"`, lança `RegraNegocioException`;
3. o status é alterado para `"CANCELADA"`;
4. as quantidades são devolvidas ao estoque via `item.devolverEstoque(qtd)`.

### Faturamento

`obterRelatorioFaturamento(int ano, Integer mes)` filtra vendas com status `"REALIZADA"` e calcula `faturamentoTotal`, `quantidadeVendas`, `ticketMedio` e `percentualAtingidoMEI`.

### Recibo

`gerarRecibo(Long id)` retorna uma representação textual da venda (texto simples).

---

# 17. Camada Repository

A camada `repository` utiliza Spring Data JPA.

Responsabilidades:

* persistência;
* consultas;
* busca de entidades;
* atualização;
* remoção.

---

## 17.1. `UsuarioRepository`

Consulta usuários por e-mail:

```java
findByEmail(String email)
```

---

## 17.2. `ClienteRepository`

Responsável por consultas relacionadas aos clientes:

```java
existsByCpfCnpj(String cpfCnpj)
findByCpfCnpj(String cpfCnpj)
```

---

## 17.3. `ItemRepository`

Responsável pelas consultas de produtos:

```java
findBySku(String sku)
findByAtivoTrue()   // utilizado na listagem — retorna apenas itens ativos
```

---

## 17.4. `VendaRepository`

Responsável pelas consultas relacionadas às vendas.

Pode realizar consultas por:

* ID;
* período;
* status;
* intervalo de datas.

Essas consultas também podem ser utilizadas para cálculo do faturamento.

---

# 18. Camada Exception

A camada `exception` centraliza o tratamento dos erros da aplicação.

---

## 18.1. `RegraNegocioException`

Exceção personalizada utilizada quando uma regra de negócio é violada.

Exemplos:

* estoque insuficiente;
* tentativa de cancelar venda já cancelada;
* operação não permitida.

---

## 18.2. `GlobalExceptionHandler`

Utiliza:

```java
@RestControllerAdvice
```

Sua função é capturar exceções e transformá-las em respostas HTTP padronizadas.

Entre os tratamentos estão:

```java
@ExceptionHandler(MethodArgumentNotValidException.class)
```

e:

```java
@ExceptionHandler(RegraNegocioException.class)
```

---

## 18.3. `ErroResposta`

É um `Record` responsável pela estrutura padronizada dos erros.

Estrutura:

```json
{
  "timestamp": "...",
  "status": 400,
  "erro": "...",
  "mensagem": "...",
  "detalhes": []
}
```

---

# 19. Fluxo de Autenticação JWT

O processo de autenticação segue o fluxo:

```text
┌──────────────┐
│    Cliente   │
└──────┬───────┘
       │
       │ username + password
       ▼
┌─────────────────────┐
│ POST /api/auth/login│
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│    AuthService      │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│ UsuarioRepository   │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│ PasswordEncoder     │
│      BCrypt         │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│     JWT Provider    │
└──────────┬──────────┘
           │
           ▼
       JWT Token
           │
           ▼
┌─────────────────────┐
│ Cliente utiliza     │
│ Bearer Token        │
└─────────────────────┘
```

Nas requisições seguintes:

```http
Authorization: Bearer <token>
```

O `JwtAuthenticationFilter` valida o token e registra a autenticação no contexto de segurança.

---

# 20. Fluxo de Registro de Venda

```text
Cliente
   │
   │ POST /api/vendas
   ▼
VendaController
   │
   │ @Valid
   ▼
VendaRequestDTO
   │
   ▼
VendaService
   │
   ├── Verifica produto
   │
   ├── Verifica quantidade
   │
   ├── Verifica estoque
   │
   ├── Calcula subtotal
   │
   ├── Calcula total
   │
   ├── Baixa estoque
   │
   └── Salva venda
   │
   ▼
VendaResponseDTO
   │
   ▼
HTTP 200 / 201
```

---

# 21. Fluxo de Cancelamento

```text
Cliente
   │
   │ PUT /api/vendas/{id}/cancelar
   ▼
VendaController
   │
   ▼
VendaService
   │
   ├── Localiza venda
   │
   ├── Verifica status
   │
   ├── Altera para CANCELADA
   │
   ├── Restaura estoque
   │
   └── Persiste alterações
   │
   ▼
VendaResponseDTO
```

---

# 22. Principais Endpoints

## Autenticação

| Método | Endpoint              | Descrição         |
| ------ | --------------------- | ----------------- |
| `POST` | `/api/auth/login`     | Realizar login    |
| `POST` | `/api/auth/registrar` | Cadastrar usuário |

## Clientes

| Método | Endpoint             | Descrição         |
| ------ | -------------------- | ----------------- |
| `POST` | `/api/clientes`      | Cadastrar cliente |
| `GET`  | `/api/clientes`      | Listar clientes   |
| `GET`  | `/api/clientes/{id}` | Buscar cliente    |

## Itens

| Método   | Endpoint          | Descrição                       |
| -------- | ----------------- | ------------------------------- |
| `POST`   | `/api/itens`      | Cadastrar item                  |
| `GET`    | `/api/itens`      | Listar itens ativos             |
| `GET`    | `/api/itens/{id}` | Buscar item por ID              |
| `PUT`    | `/api/itens/{id}` | Atualizar item                  |
| `DELETE` | `/api/itens/{id}` | Desativar item (soft-delete)    |

## Vendas

| Método | Endpoint                              | Descrição                   |
| ------ | ------------------------------------- | --------------------------- |
| `POST` | `/api/vendas`                         | Registrar venda             |
| `GET`  | `/api/vendas`                         | Listar vendas (ROLE_MEI)    |
| `PUT`  | `/api/vendas/{id}/cancelar`           | Cancelar venda              |
| `GET`  | `/api/vendas/{id}/recibo`             | Emitir recibo (text/plain)  |
| `GET`  | `/api/vendas/faturamento?ano=&mes=`   | Relatório de faturamento    |

---

# 23. Banco de Dados

O script de criação do banco PostgreSQL está em `Docs/banco-de-dados.sql`.

Tabelas criadas:

| Tabela          | Entidade   | Observação                                    |
| --------------- | ---------- | --------------------------------------------- |
| `tb_usuario`    | `Usuario`  | Coluna `email` única; CHECK na `role`         |
| `tb_cliente`    | `Cliente`  | Coluna `cpf_cnpj` única                       |
| `tb_item`       | `Item`     | CHECK estoque ≥ 0; campo `version` para OCC   |
| `tb_venda`      | `Venda`    | FK nullable para `tb_cliente`                 |
| `tb_item_venda` | `ItemVenda`| Armazena preço e custo no momento da venda    |

Para executar:

```bash
psql -U postgres -d sistema_mei -f Docs/banco-de-dados.sql
```

---

# 24. Tratamento de Erros

A API utiliza respostas padronizadas.

Exemplo:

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

| Código                      | Significado                         |
| --------------------------- | ----------------------------------- |
| `200 OK`                    | Operação realizada com sucesso      |
| `201 Created`               | Recurso criado                      |
| `400 Bad Request`           | Dados inválidos ou regra de negócio |
| `401 Unauthorized`          | Não autenticado                     |
| `403 Forbidden`             | Sem permissão                       |
| `404 Not Found`             | Recurso não encontrado              |
| `409 Conflict`              | Conflito de operação                |
| `500 Internal Server Error` | Erro interno                        |

---

# 24. Relatório de Testes

Este capítulo registra a execução dos testes relacionados a:

* DTOs;
* Bean Validation;
* validação em cascata;
* regras de negócio;
* tratamento global de exceções;
* controle de estoque;
* cancelamento de vendas.

---

## 24.1. Ambiente de Execução

| Item       | Configuração       |
| ---------- | ------------------ |
| Ferramenta | Thunder Client     |
| IDE        | Visual Studio Code |
| Banco      | H2 Database (profile `test`) |
| Servidor   | Spring Boot        |
| Porta      | `8080`             |

---

# 25. Teste 1 — Bean Validation

## Cadastro de Item com Dados Inválidos

### Objetivo

Validar a recusa da criação de produto quando os campos obrigatórios estão vazios ou possuem valores fora dos limites permitidos.

### Endpoint

```http
POST /api/itens
```

### JSON enviado

```json
{
  "nome": "",
  "sku": "TECL-01",
  "precoVenda": -50.00,
  "custo": 0,
  "qtdEstoque": -2
}
```

### Procedimento

Foi enviada uma requisição contendo:

* nome vazio;
* preço de venda negativo;
* quantidade em estoque negativa.

### Resultado

**Status `400 Bad Request`**

### Resposta

```json
{
  "timestamp": "2026-09-23T00:10:22.027801200Z",
  "status": 400,
  "erro": "Erro de Validação",
  "mensagem": "Um ou mais campos contêm valores inválidos",
  "detalhes": [
    "qtdEstoque: A quantidade em estoque não pode ser negativa",
    "nome: O nome é obrigatório",
    "precoVenda: O preço de venda deve ser maior que zero"
  ]
}
```

### Conclusão

O teste confirmou que o Bean Validation está impedindo a entrada de dados inválidos.

---

# 26. Teste 2 — Validação em Cascata

## Registro de Venda com Quantidade Inválida

### Objetivo

Verificar se a anotação `@Valid` aplicada à lista de itens do `VendaRequestDTO` executa corretamente a validação dos objetos internos.

### Endpoint

```http
POST /api/vendas
```

### JSON enviado

```json
{
  "itens": [
    {
      "itemId": 1,
      "quantidade": 0
    }
  ]
}
```

### Procedimento

Foi enviada uma venda contendo quantidade `0`.

### Resultado

**Status `400 Bad Request`**

### Resposta

```json
{
  "timestamp": "2026-09-23T00:11:46.001668600Z",
  "status": 400,
  "erro": "Erro de Validação",
  "mensagem": "Um ou mais campos contêm valores inválidos",
  "detalhes": [
    "itens[0].quantidade: A quantidade deve ser de no mínimo 1"
  ]
}
```

### Conclusão

O teste confirmou o funcionamento da validação em cascata através do `@Valid`.

---

# 27. Teste 3 — Regra de Estoque

## Venda com Estoque Insuficiente

### Objetivo

Garantir que o sistema impeça a venda de uma quantidade superior ao estoque disponível.

### Pré-requisito

Produto:

```text
Mouse Gamer
```

Quantidade disponível:

```text
5 unidades
```

### Endpoint

```http
POST /api/vendas
```

### JSON enviado

```json
{
  "itens": [
    {
      "itemId": 1,
      "quantidade": 10
    }
  ]
}
```

### Procedimento

Foi solicitada a venda de `10` unidades enquanto havia apenas `5` disponíveis.

### Resultado

**Status `400 Bad Request`**

### Resposta

```json
{
  "timestamp": "2026-09-22T23:53:58.825387400Z",
  "status": 400,
  "erro": "Regra de Negócio",
  "mensagem": "Estoque insuficiente para o item 'Mouse Gamer'. Disponível: 5",
  "detalhes": null
}
```

### Conclusão

O teste confirmou que a regra de negócio impede vendas superiores ao estoque disponível.

---

# 28. Teste 4 — Cancelamento e Estorno

## Cancelamento de Venda e Restauração do Estoque

### Objetivo

Confirmar que o cancelamento:

* altera o status da venda;
* restaura a quantidade vendida;
* mantém as informações da venda registradas.

### Fluxo Executado

#### 1. Cadastro

Foi cadastrado:

```text
Produto: Teclado Mecânico
Estoque inicial: 10
```

#### 2. Venda

Foi registrada uma venda de:

```text
3 unidades
```

Após a venda:

```text
Estoque: 7 unidades
```

#### 3. Cancelamento

Foi executado:

```http
PUT /api/vendas/1/cancelar
```

### Resultado

**Status `200 OK`**

### Resposta

```json
{
  "id": 1,
  "dataHora": "2026-09-22T21:14:10.627808",
  "valorTotal": 600.00,
  "status": "CANCELADA",
  "itens": [
    {
      "itemId": 1,
      "nomeItem": "Teclado Mecânico",
      "quantidade": 3,
      "precoVendido": 200.00,
      "subTotal": 600.00
    }
  ]
}
```

### Verificação do Estoque

Foi executada:

```http
GET /api/itens
```

O estoque retornou para:

```text
10 unidades
```

### Conclusão

O teste confirmou que o cancelamento restaura automaticamente a quantidade vendida.

---

# 29. Conclusão dos Testes

Os testes realizados para os **DTOs, Bean Validation, validação em cascata, regras de negócio e tratamento global de exceções** foram concluídos com os resultados esperados.

Foram validados os seguintes comportamentos:

* bloqueio de nome vazio;
* bloqueio de preço negativo;
* bloqueio de estoque negativo;
* validação de quantidade mínima de venda;
* validação em cascata com `@Valid`;
* bloqueio de venda com estoque insuficiente;
* cancelamento de venda;
* alteração do status para `CANCELADA`;
* restauração automática do estoque;
* padronização das respostas de erro.

Com base nos testes documentados, o sistema apresenta uma estrutura consistente de validação de dados e aplicação das regras de negócio.

---

# 30. Próximas Evoluções

O projeto possui espaço para evolução além do MVP.

## Fase 2

### Emissão de Nota Fiscal

* integração ou simulação de comunicação com serviços fiscais;
* geração de documentos fiscais;
* armazenamento de informações fiscais.

### Logística

Possibilidade de acompanhar estados como:

```text
Pendente
Em Rota
Entregue
Cancelado
```

### Financeiro Avançado

* contas a pagar;
* contas a receber;
* fornecedores;
* relatórios financeiros.

---

# 31. Considerações Finais

O **Sistema MEI** apresenta uma arquitetura organizada para uma aplicação Spring Boot, utilizando separação de responsabilidades entre as principais camadas do backend.

A combinação de:

* Spring Boot;
* Spring Security;
* JWT;
* Spring Data JPA;
* Hibernate;
* Bean Validation;
* DTOs;
* tratamento global de exceções;
* controle de concorrência;
* banco de dados relacional;

fornece uma base adequada para o desenvolvimento e evolução do sistema.

A documentação também registra os principais componentes da aplicação e apresenta evidências de testes realizados sobre regras importantes, especialmente validação de dados, estoque, vendas e cancelamento.

O projeto encontra-se estruturado para receber novas funcionalidades sem comprometer a organização das camadas existentes.

---
