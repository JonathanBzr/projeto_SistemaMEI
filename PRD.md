# Product Requirements Document (PRD) - `projeto_SistemaMEI`

## 1. Visão do Produto e Perfis de Usuário

### Visão do Produto
O **`projeto_SistemaMEI`** é um sistema de gestão empresarial voltado para o Microempreendedor Individual (MEI). O principal objetivo do produto é centralizar e simplificar a operação diária do pequeno negócio, oferecendo ferramentas unificadas para controle de estoque, frente de caixa (vendas), gestão financeira (fluxo de caixa) e logística básica. O sistema visa mitigar a desorganização comum em microempresas, fornecendo uma base tecnológica escalável (via APIs RESTful) e segura, que permite ao empreendedor tomar decisões baseadas em dados estruturados.

### Perfis de Usuário (Personas / RBAC)
O sistema adota um modelo de Controle de Acesso Baseado em Funções (RBAC - *Role-Based Access Control*), garantindo o princípio do menor privilégio.

1. **MEI (Dono / Administrador):**
   * **Descrição:** É o proprietário do negócio. Precisa de visão holística e controle total sobre a operação.
   * **Permissões (Full Access):** Gerenciamento de usuários (cadastro de vendedores), controle de fluxo de caixa, gestão de estoque e fornecedores, aprovação de simulação de notas fiscais, relatórios gerenciais e acompanhamento logístico total.
2. **Vendedor (Funcionário):**
   * **Descrição:** Colaborador contratado pelo MEI para auxiliar no atendimento ao público e efetivação de vendas.
   * **Permissões (Restricted Access):** Acesso limitado ao módulo de Frente de Caixa (PDV), cadastro de clientes, consulta de disponibilidade de itens no estoque e mudança de status logístico de entregas associadas às suas vendas. Não possui acesso a dados financeiros globais ou configurações do sistema.

---

## 2. Escopo do MVP vs. Fases Futuras

Para viabilizar a entrega acadêmica garantindo um ciclo de desenvolvimento funcional de ponta a ponta, o projeto é dividido em escopos.

### MVP (Produto Mínimo Viável) - Fase 1
O MVP foca nas operações essenciais (o "caminho feliz" para o MEI abrir a loja, vender e fechar o caixa).
* **Segurança:** Autenticação (Login) e Autorização via JWT (separação de perfis MEI vs. Vendedor).
* **Cadastros Base (CRUD):** Itens/Produtos, Clientes e Vendedores.
* **Estoque Básico:** Entrada manual de itens e baixa automática via sistema de vendas.
* **Módulo de Vendas (PDV):** Registro de vendas vinculando vendedor, cliente e itens.
* **Emissão de Recibos:** Geração de recibo simples da venda (em formato texto ou PDF simplificado).
* **Fluxo de Caixa (Visão Simplificada):** Registro de entradas (receitas das vendas cadastradas).

### Fases Futuras - Fase 2
Funcionalidades que agregam valor, mas não são bloqueantes para o funcionamento inicial do negócio.
* **Emissão de Notas Fiscais (Simulada):** Geração de payload e simulação de comunicação/retorno de uma API de SEFAZ.
* **Controle de Logística (Status):** Gestão de entregas (Pendente, Em Rota, Entregue, Cancelado).
* **Módulo Financeiro Avançado:** Controle de Contas a Pagar (despesas) e cadastro de Fornecedores, gerando um Fluxo de Caixa completo (Entradas - Saídas).
* **Histórico de Vendas Avançado:** Geração de relatórios filtráveis (por período, vendedor, produto) com paginação e ordenação na API.

---

## 3. Backlog de Produto (MVP)

| ID | Módulo / Épico | Título da História | História do Usuário (User Story) | Critérios de Aceite | Prioridade | Valor de Negócio |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **US01** | Autenticação | Login no Sistema | Como um **usuário (MEI ou Vendedor)**, quero **fazer login com credenciais seguras** para que **eu possa acessar as funcionalidades permitidas ao meu perfil.** | 1. O sistema deve validar e-mail e senha.<br>2. Deve retornar um token JWT com as *roles* do usuário.<br>3. Senhas devem estar em *hash* no DB. | Must | Alto |
| **US02** | Cadastros | Cadastro de Itens | Como um **MEI**, quero **cadastrar, editar e excluir itens no sistema** para que **eu possa manter um catálogo de produtos atualizado.** | 1. Campos obrigatórios: Nome, Preço, Custo, SKU, Qtd.<br>2. Vendedores não acessam este módulo.<br>3. Sem SKUs duplicados. | Must | Alto |
| **US03** | Cadastros | Cadastro de Clientes | Como um **Vendedor ou MEI**, quero **registrar os dados dos clientes** para que **eu possa vinculá-los às vendas futuras.** | 1. Campos: Nome, CPF/CNPJ (com validação), Telefone.<br>2. Deve ser possível buscar clientes pelo CPF. | Must | Médio |
| **US04** | Vendas (PDV) | Registro de Venda | Como um **Vendedor**, quero **registrar uma nova venda incluindo múltiplos itens** para que **a receita seja computada e o estoque atualizado.** | 1. Calcular subtotal.<br>2. Baixa automática no estoque ao confirmar.<br>3. Bloquear venda sem saldo no estoque. | Must | Alto |
| **US05** | Vendas | Emissão de Recibo | Como um **Vendedor ou MEI**, quero **emitir um recibo após a venda** para que **o cliente tenha um comprovante da compra.** | 1. Conter dados da loja, data, itens e valor.<br>2. Endpoint para download/visualização do recibo. | Should | Médio |
| **US06** | Financeiro | Fluxo de Caixa | Como um **MEI**, quero **visualizar o fluxo de caixa diário/mensal consolidado** para que **eu saiba o quanto o negócio faturou.** | 1. Vendedores não têm acesso.<br>2. Endpoint deve retornar a soma das vendas em um período. | Must | Alto |
| **US07** | Estoque | Consulta de Estoque | Como um **Vendedor**, quero **consultar a quantidade disponível de um item** para que **eu saiba se posso oferecê-lo ao cliente.** | 1. Visualização e saldo apenas (somente leitura).<br>2. Busca por nome ou SKU. | Must | Alto |

---

## 4. Requisitos Não Funcionais e Arquitetura

### 4.1. Requisitos Não Funcionais (RNFs)
* **RNF01 - Interoperabilidade:** O sistema deve expor seus serviços exclusivamente através de uma API RESTful, utilizando o formato JSON para troca de mensagens, garantindo que o front-end seja totalmente agnóstico.
* **RNF02 - Segurança:** A API deve ser protegida por autenticação *Stateless* utilizando tokens JWT (JSON Web Tokens). O acesso aos *endpoints* deve ser validado via RBAC, distinguindo as permissões de `ROLE_MEI` e `ROLE_VENDEDOR`.
* **RNF03 - Manutenibilidade:** O código back-end deve seguir os princípios do *Clean Code* e o padrão de projeto MVC adaptado para APIs (separação clara entre *Controllers*, *Services* e *Repositories*).
* **RNF04 - Persistência Agnostica:** O acesso a dados deve ser abstraído pelo Spring Data JPA, permitindo que o banco de dados relacional seja trocado facilmente (ex: PostgreSQL em produção, H2 em desenvolvimento/testes).

### 4.2. Visão Arquitetural RESTful e Justificativa Acadêmica
* **Sistemas Corporativos (Robustez e Padronização):** A escolha do ecossistema **Java com Spring Boot** justifica-se pela forte adoção corporativa. O uso do **Spring Data JPA** demonstra a aplicação prática do mapeamento objeto-relacional (ORM), reduzindo o *boilerplate code* e garantindo a integridade transacional (`@Transactional`). A separação em camadas isola regras de negócio e facilita manutenções e testes.
* **Sistemas Web (Comunicação e Desacoplamento):** A arquitetura **API RESTful** atende aos princípios da web moderna. O back-end *stateless* e orientado a recursos (ex: `GET /api/vendas`, `POST /api/itens`) promove o **baixo acoplamento** entre cliente e servidor, permitindo que diferentes interfaces (Web, Mobile) consumam os dados sem alterar a lógica de negócios central.

---

## 5. Modelagem do Sistema (UML)

## 5. Modelagem do Sistema (UML)

### 5.1. Diagrama de Casos de Uso (MVP)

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

### 5.2. Diagrama de Classes (Camada de Domínio)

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
