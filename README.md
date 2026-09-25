# projeto_SistemaMEI

> Repositório para o projeto em Java, utilizando Frameworks e Spring Boot para as disciplinas de **Sistemas Corporativos** e **Sistemas Web**.

Sistema de gestão empresarial voltado para o **Microempreendedor Individual (MEI)**, com foco em centralizar e simplificar operações como controle de estoque, frente de caixa (PDV), gestão financeira e logística básica.

O projeto utiliza uma **API RESTful** como base da aplicação, com controle de acesso por perfil e uma arquitetura organizada em camadas para facilitar manutenção e evolução futura.

## 📌 Objetivo do Projeto

O `projeto_SistemaMEI` foi desenvolvido para auxiliar pequenos negócios na organização de suas operações diárias.

O sistema busca reunir, em uma única solução:

* Controle de usuários e permissões;
* Cadastro de itens/produtos;
* Cadastro de clientes;
* Controle básico de estoque;
* Registro de vendas por meio de PDV;
* Emissão de recibos;
* Controle simplificado do fluxo de caixa;
* Preparação para futuras funcionalidades fiscais, financeiras e logísticas.

## 👥 Perfis de Usuário

O sistema utiliza **RBAC (Role-Based Access Control)**, permitindo que cada perfil tenha somente as permissões necessárias para suas atividades.

### MEI / Dono

Possui acesso completo ao sistema, incluindo:

* Gerenciamento de usuários;
* Fluxo de caixa;
* Gestão de estoque;
* Gestão de fornecedores;
* Relatórios gerenciais;
* Controle logístico.

### Vendedor

Possui acesso restrito às operações relacionadas ao atendimento e às vendas:

* Login no sistema;
* Cadastro de clientes;
* Consulta de estoque;
* Registro de vendas no PDV;
* Emissão de recibos;
* Atualização do status logístico de suas próprias vendas.

## 🚀 Escopo do Projeto

### MVP — Fase 1

O Produto Mínimo Viável contempla:

* Autenticação e autorização por JWT;
* Separação entre os perfis MEI e Vendedor;
* CRUD de itens/produtos;
* CRUD de clientes;
* CRUD de vendedores;
* Entrada manual de estoque;
* Baixa automática de estoque durante uma venda;
* Registro de vendas no PDV;
* Geração de recibo simples;
* Registro das receitas provenientes das vendas no fluxo de caixa.

### Fase 2 — Futuro

Funcionalidades planejadas para evolução do sistema:

* Emissão de NFe e simulação de comunicação com API da SEFAZ;
* Controle de logística e entregas;
* Estados de entrega: Pendente, Em Rota, Entregue e Cancelado;
* Módulo financeiro avançado;
* Contas a pagar;
* Gestão de fornecedores.

## 📋 Backlog do Produto

| ID       | Módulo    | História de Usuário |    Status   | Prioridade |
| :------- | :-------- | :------------------ | :---------: | :--------: |
| **US01** | Auth      | Login no Sistema    |  ❌ Pendente |    Must    |
| **US02** | Cadastros | Gerir Itens         |  🟡 Parcial |    Must    |
| **US03** | Cadastros | Gerir Clientes      |  ❌ Pendente |    Must    |
| **US04** | Vendas    | Registrar Venda     | ✅ Concluído |    Must    |
| **US05** | Vendas    | Emitir Recibo       |  ❌ Pendente |   Should   |
| **US06** | Finanças  | Fluxo de Caixa      |  ❌ Pendente |    Must    |
| **US07** | Estoque   | Consultar Saldo     | ✅ Concluído |    Must    |

## ⚙️ Regras de Negócio

### Controle de concorrência

O controle de estoque utiliza **bloqueio otimista com `@Version` do JPA**, evitando que duas operações concorrentes consigam concretizar vendas incompatíveis com o saldo disponível.

### Cancelamento de venda

O endpoint:

```text
PUT /api/vendas/{id}/cancelar
```

permite cancelar uma venda e realizar automaticamente o estorno dos itens para o estoque.

### Token JWT expirado

Quando implementado o módulo de autenticação, um token expirado deverá resultar em:

```text
401 Unauthorized
```

## 🛠️ Stack Tecnológica

### Back-end

* Java;
* Spring Boot;
* Spring Web;
* Spring Security + JWT;
* Spring Boot Validation;
* Spring Data JPA;
* Springdoc OpenAPI / Swagger.

### Banco de Dados

| Profile | Banco | Finalidade                                  |
| :------ | :---- | :------------------------------------------ |
| `dev`   | H2    | Desenvolvimento e testes rápidos em memória |
| `prod`  | MySQL | Persistência real em produção               |

## 🏗️ Arquitetura

A aplicação segue uma organização em camadas:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
Database
```

Os **DTOs (Data Transfer Objects)** são utilizados para separar os dados de entrada/saída das entidades de domínio.

## 📊 Métricas de Sucesso

* **Performance do PDV:** `POST /api/vendas` deve responder em menos de 500 ms;
* **Taxa de erro:** evitar erros de concorrência e falhas de atualização do estoque;
* **Segurança:** endpoints restritos devem retornar `403 Forbidden` quando acessados por perfil sem permissão.

## 📐 Diagrama de Casos de Uso

```mermaid
flowchart LR
    MEI(["👤 MEI / Dono"])
    VEND(["👤 Vendedor"])

    UC_Login("Fazer Login no Sistema")
    UC_Itens("Gerenciar Itens/Estoque")
    UC_Clientes("Gerenciar Clientes")
    UC_Venda("Registrar Venda / PDV")
    UC_Recibo("Emitir Recibo de Venda")
    UC_Fluxo("Visualizar Fluxo de Caixa")
    UC_Consulta("Consultar Saldo de Estoque")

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
    MEI --> UC_Recibo
    MEI --> UC_Fluxo
```

## 🧩 Diagrama de Classes

```mermaid
classDiagram
    class Usuario {
        +Long id
        +String nome
        +String email
        +String senhaHash
        +String perfil
        +login()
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
        +Double precoVenda
        +Double custo
        +Integer qtdEstoque
        +atualizarEstoque(Integer qtd)
    }

    class Venda {
        +Long id
        +String dataHora
        +Double valorTotal
        +String status
        +calcularTotal()
        +gerarRecibo()
    }

    class ItemVenda {
        +Long id
        +Integer quantidade
        +Double precoUnitario
        +Double subTotal
    }

    Usuario "1" -- "*" Venda : registra >
    Cliente "1" -- "*" Venda : realiza >
    Venda "1" *-- "*" ItemVenda : possui >
    ItemVenda "*" -- "1" Item : referente a >
```

## 🔐 Segurança

A estratégia de segurança prevista para o sistema utiliza:

* Autenticação por JWT;
* Autorização baseada em roles;
* Senhas armazenadas com Bcrypt;
* Controle de acesso seguindo o princípio do menor privilégio;
* Respostas `401 Unauthorized` para autenticação inválida/expirada;
* Respostas `403 Forbidden` para usuários sem permissão.

## 📈 Status Atual do MVP

| Área                | Situação    |
| :------------------ | :---------- |
| Autenticação / JWT  | ❌ Pendente  |
| Gestão de Itens     | 🟡 Parcial  |
| Gestão de Clientes  | ❌ Pendente  |
| Registro de Vendas  | ✅ Concluído |
| Emissão de Recibos  | ❌ Pendente  |
| Fluxo de Caixa      | ❌ Pendente  |
| Consulta de Estoque | ✅ Concluído |

## 🎯 Prioridades

As histórias classificadas como **Must** representam os requisitos prioritários do MVP. A história **US05 — Emitir Recibo** está classificada como **Should**.

## 👨‍💻 Projeto Acadêmico

Este projeto foi estruturado como uma aplicação de gestão empresarial para MEIs, utilizando uma API RESTful com Spring Boot, banco de dados relacional e controle de acesso por funções.

O objetivo da primeira fase é entregar um MVP funcional, com base preparada para receber as funcionalidades das fases futuras.

