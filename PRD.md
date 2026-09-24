# Product Requirements Document (PRD) - `projeto_SistemaMEI` (Atualizado)

## 1. Visão do Produto e Perfis de Usuário

### Visão do Produto
O **`projeto_SistemaMEI`** é um sistema de gestão empresarial voltado para o Microempreendedor Individual (MEI). O principal objetivo do produto é centralizar e simplificar a operação diária do pequeno negócio, oferecendo ferramentas unificadas para controle de estoque, frente de caixa (vendas), gestão financeira (fluxo de caixa) e logística básica. O sistema visa mitigar a desorganização comum em microempresas, fornecendo uma base tecnológica escalável (via APIs RESTful) e segura.

### Perfis de Usuário (Personas / RBAC)
O sistema adota um modelo de Controle de Acesso Baseado em Funções (RBAC - *Role-Based Access Control*), garantindo o princípio do menor privilégio.

1. **MEI (Dono / Administrador):**
   * **Permissões (Full Access):** Gerenciamento de usuários, fluxo de caixa, gestão de estoque e fornecedores, relatórios gerenciais e controle logístico total.
2. **Vendedor (Funcionário):**
   * **Permissões (Restricted Access):** Acesso ao módulo de Frente de Caixa (PDV), cadastro de clientes, consulta de estoque e atualização de status logístico de suas próprias vendas.

---

## 2. Escopo do MVP vs. Fases Futuras

### MVP (Produto Mínimo Viável) - Fase 1
* **Segurança:** Autenticação (Login) e Autorização via JWT (separação de perfis MEI vs. Vendedor).
* **Cadastros Base (CRUD):** Itens/Produtos, Clientes e Vendedores.
* **Estoque Básico:** Entrada manual e baixa automática via PDV.
* **Módulo de Vendas (PDV):** Registro de vendas vinculando vendedor, cliente e itens.
* **Emissão de Recibos:** Geração de recibo simples.
* **Fluxo de Caixa (Simplificado):** Registro de receitas das vendas.

### Fases Futuras - Fase 2
* **Emissão de NFe:** Simulação de comunicação com API de SEFAZ.
* **Controle de Logística:** Gestão de entregas (Pendente, Em Rota, Entregue, Cancelado).
* **Módulo Financeiro Avançado:** Contas a Pagar e Fornecedores.

---

## 3. Backlog de Produto (MVP)

| ID | Módulo | Título da História | Critérios de Aceite | Status | Prioridade |
| :--- | :--- | :--- | :--- | :---: | :--- |
| **US01** | Auth | Login no Sistema | 1. Validar e-mail e senha. 2. Retornar token JWT com *roles*. 3. Senhas em *hash* (Bcrypt). | ❌ Pendente | Must |
| **US02** | Cadastros | Gerir Itens | 1. Campos: Nome, Preço, Custo, SKU, Qtd. 2. Bloqueado para vendedores. 3. SKU único. | 🟡 Parcial | Must |
| **US03** | Cadastros | Gerir Clientes | 1. Campos: Nome, CPF/CNPJ (com validação), Telefone. | ❌ Pendente | Must |
| **US04** | Vendas | Registrar Venda | 1. Calcular subtotal. 2. Baixa automática no estoque. 3. Bloquear sem saldo. | ✅ Concluído | Must |
| **US05** | Vendas | Emitir Recibo | 1. Conter dados da loja, itens, data e valor. 2. Endpoint para download. | ❌ Pendente | Should |
| **US06** | Finanças | Fluxo de Caixa | 1. Retornar soma das vendas no período. 2. Acesso exclusivo do MEI. | ❌ Pendente | Must |
| **US07** | Estoque | Consultar Saldo | 1. Somente leitura. 2. Busca por nome ou SKU. | ✅ Concluído | Must |

---

## 4. Regras de Negócio e Casos de Exceção (Edge Cases)

Para garantir a robustez do sistema, os seguintes cenários de exceção foram/serão tratados pela API:
* ✅ **Falta de Estoque Simultânea (Condição de Corrida):** O banco de dados utiliza bloqueio otimista (`@Version` no JPA) para garantir que apenas uma venda seja concretizada em acessos concorrentes.
* ✅ **Cancelamento/Estorno de Venda:** Endpoint `PUT /api/vendas/{id}/cancelar` implementado com estorno automático dos itens para o estoque e controle de estado para impedir múltiplos cancelamentos.
* ❌ **Token JWT Expirado:** Se o token expirar durante a navegação, a API retornará `401 Unauthorized` com mensagem padronizada. *(A ser implementado no módulo de Auth)*.

---

## 5. Arquitetura e Stack Tecnológico

### 5.1. Stack do Back-end (Spring Boot)
* ✅ **Spring Web:** Criação dos *endpoints* RESTful (`@RestController`).
* ❌ **Spring Security + JWT:** Para autenticação *stateless* e controle RBAC (MEI vs. Vendedor).
* ✅ **Spring Boot Validation:** Validação de dados de entrada (`@Valid`, `@NotBlank`, `@Min`, etc.) nos DTOs com respostas globais customizadas.
* ✅ **Spring Data JPA:** Mapeamento objeto-relacional e abstração do acesso a dados.
* **Banco de Dados (Profiles):** 
  * ✅ Profile `dev`: **H2 Database** (em memória) integrado para desenvolvimento e testes rápidos.
  * ❌ Profile `prod`: **MySQL** para persistência real quando em produção.
* ❌ **Springdoc OpenAPI (Swagger):** Para documentação automática e interativa dos contratos da API.

### 5.2. Requisitos Não Funcionais (RNFs)
* ✅ **RNF01 - Interoperabilidade & Contratos:** API RESTful padronizada transmitindo dados em JSON.
* ❌ **RNF02 - Segurança:** Autenticação Stateless e proteção contra acessos indevidos.
* ✅ **RNF03 - Manutenibilidade:** Uso do padrão *Clean Code*, DTOs (Data Transfer Objects) isolando as entidades e separação em camadas (Controller, Service, Repository, DTO).

---

## 6. Métricas de Sucesso (KPIs) e UX

### KPIs do MVP
1. **Performance do PDV:** O *endpoint* de registro de venda (`POST /api/vendas`) deve responder em menos de 500ms para não travar a fila do caixa.
2. **Taxa de Erro:** Zero erros de concorrência ou falhas de atualização de estoque em produção.
3. **Segurança:** 100% dos *endpoints* restritos devolvendo `403 Forbidden` quando acessados pelo perfil incorreto.

### Design e UX (Interface Agnóstica)
Embora a API seja o foco, o front-end consumidor deve seguir princípios de **Mobile-First** para o perfil do Vendedor (que operará via celular/tablet) e **Desktop** para o Dashboard do MEI (fluxo de caixa e relatórios).

---

## 7. Modelagem do Sistema (UML)

### 7.1. Diagrama de Casos de Uso (MVP)

```mermaid
flowchart LR
    %% Atores
    MEI(["👤 MEI / Dono"])
    VEND(["👤 Vendedor"])

    %% Casos de Uso
    UC_Login("Fazer Login no Sistema")
    UC_Itens("Gerenciar Itens/Estoque")
    UC_Clientes("Gerenciar Clientes")
    UC_Venda("Registrar Venda / PDV")
    UC_Recibo("Emitir Recibo de Venda")
    UC_Fluxo("Visualizar Fluxo de Caixa")
    UC_Consulta("Consultar Saldo de Estoque")

    %% Relacionamentos do Vendedor (Restrito)
    VEND --> UC_Login
    VEND --> UC_Clientes
    VEND --> UC_Consulta
    VEND --> UC_Venda
    VEND --> UC_Recibo

    %% Relacionamentos do MEI (Full Access)
    MEI --> UC_Login
    MEI --> UC_Itens
    MEI --> UC_Clientes
    MEI --> UC_Consulta
    MEI --> UC_Venda
    MEI --> UC_Recibo
    MEI --> UC_Fluxo

```
### 7.2. Diagrama de Classes (Camada de Domínio)
---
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

    %% Relacionamentos
    Usuario "1" -- "*" Venda : registra >
    Cliente "1" -- "*" Venda : realiza >
    Venda "1" *-- "*" ItemVenda : possui >
    ItemVenda "*" -- "1" Item : referente a >
