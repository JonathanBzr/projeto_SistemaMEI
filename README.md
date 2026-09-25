# 🏪 projeto_SistemaMEI

> **Sistema de gestão empresarial para Microempreendedores Individuais (MEI)**
> Projeto desenvolvido em **Java + Spring Boot** para as disciplinas de **Sistemas Corporativos** e **Sistemas Web**.

O **Sistema MEI** é uma aplicação de gestão empresarial desenvolvida para centralizar e simplificar operações de pequenos negócios, incluindo **controle de estoque, cadastro de clientes e produtos, frente de caixa (PDV), vendas e acompanhamento do faturamento do MEI**.

A aplicação utiliza uma **API RESTful**, com autenticação baseada em **JWT**, controle de acesso por funções (**RBAC**), validação de dados através de **Bean Validation**, tratamento global de exceções e arquitetura organizada em camadas.

---

## 📌 Objetivo do Projeto

O `projeto_SistemaMEI` tem como objetivo auxiliar pequenos negócios na organização de suas operações diárias por meio de uma API centralizada.

O sistema reúne funcionalidades para:

* 🔐 Autenticação e controle de permissões;
* 👤 Gerenciamento de usuários;
* 📦 Cadastro e gerenciamento de itens/produtos;
* 📊 Controle de estoque;
* 👥 Cadastro e gerenciamento de clientes;
* 🛒 Registro de vendas por meio de PDV;
* 🔄 Cancelamento de vendas com estorno automático;
* 💰 Controle do faturamento e do teto anual do MEI;
* ✅ Validação dos dados de entrada;
* ⚠️ Tratamento centralizado de exceções;
* 📚 Documentação e testes da API.

---

# 👥 Perfis de Usuário

O sistema utiliza **RBAC (Role-Based Access Control)** para controlar o acesso às funcionalidades de acordo com o perfil autenticado.

## 👑 MEI / Dono

Perfil com acesso administrativo ao sistema.

**Role:** `ROLE_MEI`

Possui acesso a:

* Gerenciamento de usuários e permissões;
* Gestão de itens e estoque;
* Gestão de clientes;
* Gestão de vendas;
* Cancelamento de vendas;
* Consulta de faturamento do MEI;
* Operações administrativas relacionadas ao estoque.

## 🧑‍💼 Vendedor

Perfil direcionado às operações de atendimento e vendas.

**Role:** `ROLE_VENDEDOR`

Possui acesso a:

* Autenticação no sistema;
* Cadastro e consulta de clientes;
* Consulta do saldo de estoque;
* Registro de vendas no PDV.

---

# 🚀 Escopo do Projeto

## 🟢 MVP — Fase 1

O **MVP encontra-se 100% concluído**, contemplando os principais requisitos definidos para a primeira fase do projeto.

### 🔐 Autenticação e Segurança

* Autenticação utilizando **Spring Security + JWT**;
* Controle de acesso baseado em roles;
* Senhas protegidas utilizando **BCrypt**;
* Proteção dos endpoints da API;
* Tratamento de autenticação inválida ou expirada;
* Separação entre `ROLE_MEI` e `ROLE_VENDEDOR`.

### 👥 Gestão de Clientes

* Cadastro de clientes;
* Consulta de clientes;
* Atualização de clientes;
* Exclusão de clientes;
* Validação de CPF/CNPJ;
* Validação de e-mail;
* Validação dos dados recebidos pela API.

### 📦 Gestão de Itens e Estoque

* Cadastro de produtos/itens;
* Consulta de itens;
* Atualização de produtos;
* Exclusão de itens;
* Controle de quantidade em estoque;
* Controle de preço de venda;
* Controle de custo;
* Identificação por SKU;
* Controle de concorrência utilizando `@Version`.

### 🛒 Frente de Caixa — PDV

* Registro de vendas;
* Associação de itens à venda;
* Cálculo de subtotais;
* Cálculo do valor total;
* Baixa automática do estoque;
* Validação da quantidade disponível;
* Associação da venda ao usuário responsável.

### 🔄 Cancelamento e Estorno

* Cancelamento de vendas;
* Alteração do status da venda para `CANCELADA`;
* Estorno automático dos itens;
* Recomposição do estoque após o cancelamento.

### 💰 Controle do Teto MEI

* Acompanhamento do faturamento;
* Controle do teto anual do MEI;
* Consulta das informações relacionadas ao faturamento.

### ⚠️ Validação e Tratamento de Erros

* Bean Validation nos DTOs;
* Validação de campos obrigatórios;
* Validação de valores numéricos;
* Validação de quantidades;
* Tratamento de erros de negócio;
* Tratamento global de exceções;
* Respostas HTTP padronizadas.

---

## 🔵 Fase 2 — Funcionalidades Futuras

Após o MVP, estão previstas funcionalidades adicionais:

* 🧾 Emissão de NF-e;
* 🔗 Simulação de comunicação com API da SEFAZ;
* 🚚 Controle de logística e entregas;
* 📍 Estados de entrega:

  * Pendente;
  * Em Rota;
  * Entregue;
  * Cancelado;
* 💰 Módulo financeiro avançado;
* 💳 Contas a pagar;
* 📦 Gestão de fornecedores.

---

# 📋 Backlog do Produto

|    ID    | Módulo       | História de Usuário                |    Status   | Prioridade |
| :------: | :----------- | :--------------------------------- | :---------: | :--------: |
| **US01** | 🔐 Auth      | Login no Sistema (JWT)             | ✅ Concluído |  **Must**  |
| **US02** | 📦 Cadastros | Gerir Itens / Produtos             | ✅ Concluído |  **Must**  |
| **US03** | 👥 Cadastros | Gerir Clientes                     | ✅ Concluído |  **Must**  |
| **US04** | 🛒 Vendas    | Registrar Venda / PDV              | ✅ Concluído |  **Must**  |
| **US05** | 🔄 Vendas    | Cancelar Venda / Estorno           | ✅ Concluído | **Should** |
| **US06** | 💰 Finanças  | Controle do Teto MEI / Faturamento | ✅ Concluído |  **Must**  |
| **US07** | 📊 Estoque   | Consultar Saldo e Baixa Automática | ✅ Concluído |  **Must**  |

### Prioridades

* **Must:** requisito essencial para o MVP.
* **Should:** requisito importante, mas de prioridade inferior aos requisitos essenciais.

---

# ⚙️ Regras de Negócio

## 🔐 1. Autenticação JWT

Os endpoints protegidos da API exigem um token JWT enviado no cabeçalho:

```http
Authorization: Bearer <token>
```

Uma requisição sem autenticação válida deve resultar em:

```http
401 Unauthorized
```

O controle de permissões é realizado através das roles definidas para cada usuário.

---

## 📦 2. Controle de Estoque

O sistema realiza a validação da quantidade disponível antes de concluir uma venda.

A baixa do estoque ocorre automaticamente após o registro da venda.

Além disso, o controle de concorrência utiliza o mecanismo de **bloqueio otimista do JPA através de `@Version`**, reduzindo o risco de inconsistências em operações simultâneas.

---

## 🔄 3. Cancelamento e Estorno

O cancelamento de uma venda é realizado através do endpoint:

```http
PUT /api/vendas/{id}/cancelar
```

Ao cancelar uma venda, o sistema:

1. Localiza a venda;
2. Verifica sua situação;
3. Altera o status para `CANCELADA`;
4. Recupera os itens vendidos;
5. Devolve as quantidades ao estoque.

### Fluxo

```text
Venda realizada
      │
      ▼
Solicitação de cancelamento
      │
      ▼
Validação da venda
      │
      ▼
Status → CANCELADA
      │
      ▼
Estorno dos itens
      │
      ▼
Estoque recomposto
```

---

## ✅ 4. Bean Validation

Os dados recebidos pela API são validados através do **Bean Validation**.

Entre as validações utilizadas estão:

* Campos obrigatórios;
* Valores numéricos válidos;
* Quantidade mínima para itens de venda;
* Quantidade de estoque não negativa;
* Preço de venda válido;
* Validação de CPF/CNPJ;
* Validação de e-mail.

Quando os dados enviados não atendem às regras, a API retorna uma resposta de erro padronizada.

---

## ⚠️ 5. Tratamento Global de Exceções

O projeto possui tratamento centralizado de exceções utilizando:

```java
@RestControllerAdvice
```

O mecanismo permite padronizar respostas de erro da API e tratar diferentes tipos de falhas, incluindo:

* Erros de validação;
* Regras de negócio;
* Recursos não encontrados;
* Falhas de autenticação;
* Falhas de autorização.

---

# 🛠️ Stack Tecnológica

## ☕ Backend

| Tecnologia            | Utilização                           |
| :-------------------- | :----------------------------------- |
| **Java 17**           | Linguagem principal                  |
| **Spring Boot 3**     | Framework principal                  |
| **Spring Web**        | Construção da API RESTful            |
| **Spring Security**   | Segurança da aplicação               |
| **JWT**               | Autenticação baseada em tokens       |
| **Spring Data JPA**   | Persistência dos dados               |
| **Hibernate**         | Mapeamento objeto-relacional         |
| **Bean Validation**   | Validação dos dados                  |
| **Springdoc OpenAPI** | Documentação da API                  |
| **Swagger UI**        | Interface para documentação e testes |
| **Maven**             | Gerenciamento do projeto             |

## 🗄️ Banco de Dados

| Profile | Banco                  | Finalidade                          |
| :------ | :--------------------- | :---------------------------------- |
| `dev`   | **H2 Database**        | Desenvolvimento e testes em memória |
| `prod`  | **MySQL / PostgreSQL** | Persistência relacional em produção |

---

# 🏗️ Arquitetura

A aplicação segue uma arquitetura organizada em camadas, separando as responsabilidades de cada parte do sistema.

```text
┌─────────────────────────────┐
│     Controller / Security   │
│        API REST + JWT       │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│           Service           │
│      Regras de negócio      │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│         Repository          │
│       Acesso aos dados      │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│          Database           │
│        H2 / MySQL           │
└─────────────────────────────┘
```

O projeto também utiliza **DTOs (Data Transfer Objects)** para separar os dados de entrada e saída da API das entidades utilizadas na persistência.

---

# 📚 Documentação

A documentação complementar do projeto está organizada na pasta:

```text
Docs/
```

Atualmente, estão disponíveis os seguintes documentos:

| Documento                                                        | Descrição                                                         |
| :--------------------------------------------------------------- | :---------------------------------------------------------------- |
| [`Docs/PRD.md`](Docs/PRD.md)                                     | Documento de Requisitos do Produto                                |
| [`Docs/arquitetura-e-pacotes.md`](Docs/arquitetura-e-pacotes.md) | Detalhamento da arquitetura, pacotes, classes e validações        |
| [`Docs/relatorio-testes-dto.md`](Docs/relatorio-testes-dto.md)   | Relatório dos testes de DTOs, validações e tratamento de exceções |

---

# 📐 Diagrama de Casos de Uso

```mermaid
flowchart LR

    MEI(["👤 MEI / Dono"])
    VEND(["👤 Vendedor"])

    UC_Login("Fazer Login no Sistema")
    UC_Itens("Gerenciar Itens / Estoque")
    UC_Clientes("Gerenciar Clientes")
    UC_Venda("Registrar Venda / PDV")
    UC_Cancelar("Cancelar Venda / Estorno")
    UC_Faturamento("Consultar Faturamento MEI")
    UC_Consulta("Consultar Saldo de Estoque")

    VEND --> UC_Login
    VEND --> UC_Clientes
    VEND --> UC_Consulta
    VEND --> UC_Venda

    MEI --> UC_Login
    MEI --> UC_Itens
    MEI --> UC_Clientes
    MEI --> UC_Consulta
    MEI --> UC_Venda
    MEI --> UC_Cancelar
    MEI --> UC_Faturamento
```

---

# 🧩 Diagrama de Classes

```mermaid
classDiagram

    class Usuario {
        +Long id
        +String username
        +String password
        +Role role
    }

    class Cliente {
        +Long id
        +String nome
        +String cpfCnpj
        +String email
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
    }

    class ItemVenda {
        +Long id
        +Integer quantidade
        +BigDecimal precoVendido
        +BigDecimal subTotal
    }

    Usuario "1" -- "*" Venda : registra
    Cliente "1" -- "*" Venda : realiza
    Venda "1" *-- "*" ItemVenda : possui
    ItemVenda "*" -- "1" Item : referente
```

---

# 📈 Status Atual do MVP

O MVP encontra-se **100% concluído**, de acordo com o estado informado para o projeto.

| Área                                  |   Situação  |
| :------------------------------------ | :---------: |
| 🔐 Autenticação / JWT e Segurança     | ✅ Concluído |
| 📦 Gestão de Itens / Produtos         | ✅ Concluído |
| 👥 Gestão de Clientes                 | ✅ Concluído |
| 🛒 Registro de Vendas / PDV           | ✅ Concluído |
| 🔄 Cancelamento com Estorno           | ✅ Concluído |
| 💰 Controle de Teto / Faturamento MEI | ✅ Concluído |
| ✅ Validação de DTOs                   | ✅ Concluído |
| ⚠️ Tratamento Global de Erros         | ✅ Concluído |

### Visão geral

```text
MVP — 100% CONCLUÍDO

🔐 Autenticação / Segurança       ████████████████████ 100%
📦 Itens / Produtos               ████████████████████ 100%
👥 Clientes                       ████████████████████ 100%
🛒 Vendas / PDV                   ████████████████████ 100%
🔄 Cancelamento / Estorno         ████████████████████ 100%
💰 Teto / Faturamento MEI         ████████████████████ 100%
✅ Validação de DTOs              ████████████████████ 100%
⚠️ Tratamento de Exceções         ████████████████████ 100%
```

---

# 🔮 Próximos Passos

Com o MVP concluído, o projeto pode evoluir para uma segunda fase com funcionalidades como:

1. 🧾 Emissão de NF-e;
2. 🔗 Integração ou simulação de integração com serviços da SEFAZ;
3. 🚚 Controle de entregas e logística;
4. 💰 Módulo financeiro avançado;
5. 💳 Contas a pagar;
6. 📦 Gestão de fornecedores.

---

# 🎓 Projeto Acadêmico

O **projeto_SistemaMEI** foi desenvolvido para as disciplinas de **Sistemas Corporativos** e **Sistemas Web**.

O projeto demonstra a aplicação prática de conceitos relacionados a:

* Desenvolvimento de APIs RESTful;
* Spring Boot;
* Spring Security;
* Autenticação JWT;
* Controle de acesso baseado em funções;
* Persistência com JPA/Hibernate;
* Bean Validation;
* DTOs;
* Tratamento global de exceções;
* Regras de negócio;
* Controle de estoque;
* Desenvolvimento de sistemas corporativos.

---

## 📌 Resumo do Projeto

```text
                    projeto_SistemaMEI
                           │
                           ▼
                     Java 17
                           │
                           ▼
                    Spring Boot 3
                           │
          ┌────────────────┼────────────────┐
          ▼                ▼                ▼
     Spring Web       Spring Security     JPA
          │                │                │
          ▼                ▼                ▼
       REST API           JWT           Hibernate
          │
          ▼
     Bean Validation
          │
          ▼
     H2 / MySQL / PostgreSQL
```

---

### 📍 Status

> 🟢 **MVP 100% CONCLUÍDO**

**Versão:** `1.0.0`

**Projeto:** `projeto_SistemaMEI`

**Disciplinas:** Sistemas Corporativos e Sistemas Web
