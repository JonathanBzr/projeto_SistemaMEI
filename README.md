# projeto_SistemaMEI

> Repositório para o projeto em Java, utilizando Frameworks e Spring Boot para as disciplinas de **Sistemas Corporativos** e **Sistemas Web**.

Sistema de gestão empresarial voltado para o **Microempreendedor Individual (MEI)**, desenvolvido como uma **API REST** para apoiar operações de cadastro, estoque, vendas e consultas de faturamento.

O projeto utiliza arquitetura em camadas, Spring Boot, Spring Data JPA, Spring Security e autenticação baseada em JWT, com **PostgreSQL** como banco de dados atual.

---

## 📌 Sobre o projeto

O `projeto_SistemaMEI` busca centralizar operações comuns de um pequeno negócio em uma única aplicação, oferecendo uma base para evolução futura de funcionalidades administrativas, financeiras e logísticas.

Atualmente, o código possui funcionalidades relacionadas a:

- autenticação e registro de usuários;
- cadastro e consulta de clientes;
- cadastro, consulta, atualização e desativação de itens;
- controle básico de estoque;
- registro de vendas;
- cancelamento e estorno de vendas;
- consulta de faturamento;
- geração de recibo em texto;
- validação de dados de entrada;
- tratamento centralizado de algumas exceções.

> **Observação:** este README descreve o estado verificado no código do projeto, diferenciando funcionalidades implementadas, parciais e planejadas.

---

## 🎯 Objetivo

O objetivo do sistema é fornecer uma API organizada e segura para apoiar a gestão operacional de um pequeno negócio, permitindo evoluções futuras sem abandonar a separação de responsabilidades entre as camadas da aplicação.

---

## 👥 Perfis previstos

O projeto foi planejado com dois perfis principais:

### MEI / Dono
Perfil administrativo, previsto para possuir acesso às funcionalidades gerenciais do sistema.

### Vendedor
Perfil operacional, previsto para atuar principalmente em clientes, vendas e consulta de estoque.

### Estado atual da autorização

A autenticação via JWT está implementada, porém a **autorização por perfil (RBAC) ainda não está funcional no código atual**. O sistema exige autenticação nas rotas protegidas, mas não possui authorities/roles efetivamente aplicadas aos endpoints.

---

## 🚀 Funcionalidades atuais

### Autenticação

- Registro de usuário;
- Login;
- Geração de token JWT;
- Validação de token;
- Senhas protegidas com BCrypt;
- Segurança configurada como stateless.

### Clientes

- Cadastro de cliente;
- Listagem de clientes;
- Consulta de cliente por ID;
- Validação de dados de entrada.

> O CRUD completo ainda não está disponível: atualização e exclusão de clientes não foram encontradas no código analisado.

### Itens e estoque

- Cadastro de itens;
- Consulta de itens;
- Consulta de saldo de estoque por meio dos itens;
- Atualização de item e estoque;
- Desativação lógica de item;
- Verificação de estoque disponível;
- Baixa automática durante a venda;
- Restauração do estoque durante o cancelamento.

### Vendas

- Registro de vendas;
- Associação opcional com cliente;
- Inclusão de itens na venda;
- Cálculo de subtotal;
- Cálculo de valor total;
- Registro do preço e custo do item no momento da venda;
- Baixa automática do estoque;
- Bloqueio de venda com estoque insuficiente;
- Cancelamento de venda;
- Estorno automático dos itens para o estoque;
- Controle transacional com `@Transactional`.

### Faturamento e recibo

- Consulta de faturamento por ano e, opcionalmente, mês;
- Geração de recibo em formato `text/plain`.

---

## 📋 Backlog do MVP

| ID | Módulo | História | Situação verificada |
| :--- | :--- | :--- | :---: |
| **US01** | Auth | Login no Sistema | 🟡 Parcial |
| **US02** | Cadastros | Gerir Itens | 🟡 Parcial |
| **US03** | Cadastros | Gerir Clientes | 🟡 Parcial |
| **US04** | Vendas | Registrar Venda | 🟡 Parcial |
| **US05** | Vendas | Emitir Recibo | 🟡 Parcial |
| **US06** | Finanças | Fluxo de Caixa | 🟡 Parcial |
| **US07** | Estoque | Consultar Saldo | 🟡 Parcial |

### Por que os itens estão como parciais?

O código já possui o núcleo de várias dessas funcionalidades, mas alguns requisitos documentados ainda não estão completos.

Exemplos:

- login existe, mas RBAC não está implementado;
- itens possuem operações de cadastro e manutenção, mas algumas regras documentadas não estão completas;
- clientes possuem criação e consultas, mas não atualização/exclusão;
- vendas funcionam, mas a venda não é vinculada ao vendedor autenticado;
- recibo existe, mas seus dados são mais simples que os previstos na documentação;
- há faturamento, mas ele não corresponde a um fluxo de caixa completo;
- estoque é consultável pelos endpoints de itens, sem um endpoint dedicado de saldo.

---

## 🏗️ Arquitetura

A aplicação segue uma arquitetura em camadas:

```text
Requisição HTTP
      ↓
Spring Security / JWT
      ↓
Controller
      ↓
DTO + Bean Validation
      ↓
Service
      ↓
Repository
      ↓
JPA / Hibernate
      ↓
PostgreSQL
```

### Camadas

**Controller**  
Recebe requisições HTTP, valida entradas e encaminha as operações para os services.

**DTO**  
Define os formatos de entrada e saída da API, evitando o uso direto das entidades como contrato da aplicação.

**Service**  
Concentra regras de negócio, como cálculo de venda, controle de estoque e cancelamento.

**Repository**  
Responsável pelo acesso e persistência dos dados utilizando Spring Data JPA.

**Model / Entity**  
Representa as entidades persistidas no banco de dados.

**Security**  
Responsável pela autenticação e validação dos tokens JWT.

**Exception**  
Concentra o tratamento global das principais exceções atualmente mapeadas.

---

## 🧩 Estrutura do projeto

A estrutura principal identificada no código é organizada em:

```text
src/
└── main/
    ├── java/
    │   └── demo01/
    │       ├── controller/
    │       ├── dto/
    │       ├── exception/
    │       ├── model/
    │       ├── repository/
    │       ├── security/
    │       └── service/
    │
    └── resources/
        ├── application.properties
        └── application-*.properties

Docs/

mvnw
mvnw.cmd
pom.xml
README.md
```

---

## 🧱 Entidades

### `Usuario`

Representa os usuários do sistema.

Principais dados identificados:

- `id`;
- `nome`;
- `email`;
- `senha`.

A entidade atualmente não possui um campo de perfil/role funcional relacionado à autorização.

### `Cliente`

Representa os clientes cadastrados.

Principais dados:

- `id`;
- `nome`;
- `cpfCnpj`;
- `telefone`;
- `email`.

### `Item`

Representa produtos/itens controlados pelo estoque.

Principais dados:

- `id`;
- `nome`;
- `sku`;
- `precoVenda`;
- `custo`;
- `qtdEstoque`;
- `ativo`;
- `version`.

O atributo `version` utiliza `@Version` para controle de concorrência otimista pelo JPA.

### `Venda`

Representa uma venda registrada.

Principais dados:

- `id`;
- `dataHora`;
- `valorTotal`;
- `status`;
- `cliente`;
- itens da venda.

### `ItemVenda`

Representa cada item incluído em uma venda.

Principais dados:

- `id`;
- `quantidade`;
- `precoVendido`;
- `custoNoMomentoDaVenda`;
- `subTotal`.

---

## 🔗 Relacionamentos do domínio

```mermaid
classDiagram
    class Usuario {
        +Long id
        +String nome
        +String email
        +String senha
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
        +Double precoVenda
        +Double custo
        +Integer qtdEstoque
        +Boolean ativo
        +Long version
        +abaterEstoque()
        +devolverEstoque()
    }

    class Venda {
        +Long id
        +String dataHora
        +Double valorTotal
        +String status
        +calcularTotal()
    }

    class ItemVenda {
        +Long id
        +Integer quantidade
        +Double precoVendido
        +Double custoNoMomentoDaVenda
        +Double subTotal
    }

    Cliente "0..1" -- "*" Venda
    Venda "1" *-- "*" ItemVenda
    ItemVenda "*" -- "1" Item
```

> Não existe, no código atual, uma relação entre `Usuario` e `Venda` para identificar o vendedor responsável pela operação.

---

## 🌐 Endpoints

### Auth

| Método | Endpoint | Descrição |
| :---: | :--- | :--- |
| `POST` | `/api/auth/registrar` | Registra usuário e retorna token |
| `POST` | `/api/auth/login` | Realiza login e retorna token |

### Clientes

| Método | Endpoint | Descrição |
| :---: | :--- | :--- |
| `POST` | `/api/clientes` | Cadastra cliente |
| `GET` | `/api/clientes` | Lista clientes |
| `GET` | `/api/clientes/{id}` | Busca cliente por ID |

### Itens

| Método | Endpoint | Descrição |
| :---: | :--- | :--- |
| `POST` | `/api/itens` | Cadastra item |
| `GET` | `/api/itens` | Lista itens ativos |
| `GET` | `/api/itens/{id}` | Consulta item |
| `PUT` | `/api/itens/{id}` | Atualiza item e estoque |
| `DELETE` | `/api/itens/{id}` | Desativa item logicamente |

### Vendas

| Método | Endpoint | Descrição |
| :---: | :--- | :--- |
| `POST` | `/api/vendas` | Registra venda |
| `GET` | `/api/vendas` | Lista vendas |
| `PUT` | `/api/vendas/{id}/cancelar` | Cancela venda e estorna estoque |
| `GET` | `/api/vendas/faturamento?ano={ano}&mes={mes}` | Consulta faturamento |
| `GET` | `/api/vendas/{id}/recibo` | Gera recibo em texto |

> Os endpoints acima correspondem ao código analisado. Rotas documentadas anteriormente, mas não encontradas no projeto, não foram incluídas como se estivessem implementadas.

---

## 🔐 Segurança

A API utiliza **Spring Security** com autenticação baseada em **JWT**.

### Funcionamento atual

- autenticação stateless;
- token JWT com e-mail como `subject`;
- expiração padrão configurada no serviço JWT;
- filtro para leitura do `Bearer Token`;
- validação de assinatura e expiração;
- senha armazenada com BCrypt;
- `/api/auth/**` liberado para autenticação/registro;
- demais rotas exigem autenticação.

### Limitação atual

A autorização por perfil ainda não está implementada. Não existem authorities aplicadas nem regras específicas por role nos endpoints.

---

## ✅ Validação de dados

A aplicação utiliza Bean Validation em DTOs e endpoints.

Annotations encontradas no projeto incluem:

```java
@NotBlank
@NotNull
@NotEmpty
@Positive
@Min
@Email
@Pattern
@Valid
```

O tratamento global de erros utiliza:

```java
@RestControllerAdvice
```

e a exceção de negócio:

```java
RegraNegocioException
```

Também existe uma estrutura de resposta de erro denominada `ErroResposta`.

---

## 📦 Regras de negócio importantes

### Controle de estoque

Durante o registro de uma venda:

1. o item precisa existir e estar ativo;
2. a quantidade solicitada é comparada com o estoque atual;
3. a venda é recusada quando não há saldo suficiente;
4. o estoque é baixado automaticamente;
5. o preço e o custo do item são registrados no momento da venda.

### Cancelamento de venda

Ao cancelar uma venda:

1. uma venda já cancelada não pode ser cancelada novamente;
2. os itens vendidos retornam ao estoque;
3. o status é alterado para `CANCELADA`;
4. a operação ocorre dentro de uma transação.

### Concorrência

A entidade `Item` possui:

```java
@Version
```

Esse mecanismo permite ao JPA detectar alterações concorrentes no registro do item.

Ainda não existe um tratamento específico no projeto para transformar um conflito de concorrência em uma resposta HTTP `409 Conflict`.

---

## 💰 Fluxo de uma venda

O fluxo atual de registro de venda pode ser representado assim:

```mermaid
flowchart TD
    A[Cliente envia POST /api/vendas] --> B[Spring Security]
    B --> C[VendaController]
    C --> D[Validação do VendaRequestDTO]
    D --> E[VendaService]
    E --> F[Buscar cliente, se informado]
    F --> G[Buscar itens]
    G --> H{Estoque suficiente?}
    H -- Não --> I[RegraNegocioException]
    H -- Sim --> J[Baixar estoque]
    J --> K[Criar ItemVenda]
    K --> L[Calcular subtotal e total]
    L --> M[Salvar venda]
    M --> N[Retornar HTTP 201]
```

O fluxo é transacional por meio de `@Transactional` no serviço responsável pela venda.

---

## 🗄️ Banco de dados

O projeto utiliza atualmente **PostgreSQL** como banco de dados.

A persistência é realizada por meio de:

- Spring Data JPA;
- Hibernate;
- entidades JPA;
- repositories.

### Configuração por ambiente

As configurações do banco estão nos arquivos de configuração do Spring.

> As credenciais do banco devem ser mantidas fora do código-fonte versionado, preferencialmente por variáveis de ambiente ou mecanismos de configuração apropriados para cada ambiente.

O profile `dev` é o padrão e conecta ao banco local `sistema_mei`. A URL padrão
pode ser sobrescrita pelas variáveis `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`.
Em PowerShell, configure-as antes de iniciar a aplicação:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/sistema_mei"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<senha-local>"
.\mvnw.cmd spring-boot:run
```

O profile `prod` também usa PostgreSQL e exige as três variáveis, sem valores
de credenciais definidos nos arquivos versionados. H2 está restrito ao profile
`test`, usado pela suíte automatizada; não é o banco de desenvolvimento. Em
`dev`, `ddl-auto=update` atualiza o esquema local conforme as entidades JPA.

---

## 🧪 Testes

O código atualmente possui uma classe de teste automatizado:

```text
Demo01ApplicationTests.java
```

O teste existente verifica o carregamento do contexto da aplicação por meio de `contextLoads()`.

Durante a análise do projeto, a suíte foi executada com sucesso, porém esse teste **não cobre as regras de negócio** de vendas, estoque, segurança, validações ou concorrência.

### Próxima evolução de testes

É recomendável ampliar a cobertura com testes para:

- autenticação;
- autorização;
- validações dos DTOs;
- cadastro e busca de clientes;
- operações de itens;
- registro de vendas;
- estoque insuficiente;
- cancelamento e estorno;
- concorrência com `@Version`;
- tratamento de exceções.

---

## 📚 Documentação

O projeto possui documentação complementar na pasta `Docs`.

Entre os materiais estão documentos relacionados a:

- requisitos do produto;
- arquitetura;
- fundamentos do projeto;
- testes e validações.

O README deve ser utilizado como visão geral do repositório, enquanto os documentos da pasta `Docs` podem detalhar decisões e funcionalidades específicas.

---

## 🔎 Estado atual do projeto

### Implementado

- API REST em Spring Boot;
- arquitetura em camadas;
- autenticação JWT;
- BCrypt;
- cadastro e consulta de clientes;
- operações de itens;
- controle de estoque nas vendas;
- registro de vendas;
- cancelamento e estorno;
- consulta de faturamento;
- recibo em texto;
- Bean Validation;
- tratamento global de algumas exceções;
- persistência com JPA;
- PostgreSQL.

### Parcialmente implementado

- autorização por perfil;
- CRUD completo de clientes;
- regras de validação de alguns campos;
- associação do vendedor à venda;
- recibo com todos os dados previstos na documentação;
- fluxo de caixa;
- tratamento completo de erros HTTP;
- tratamento específico de conflitos de concorrência;
- testes automatizados das regras de negócio.

### Planejado para evolução

- RBAC completo entre MEI e Vendedor;
- atualização e exclusão de clientes;
- gestão de usuários;
- fluxo de caixa completo;
- funcionalidades financeiras avançadas;
- fornecedores;
- logística e entregas;
- emissão/simulação de NF-e;
- documentação interativa com OpenAPI/Swagger;
- ampliação da suíte de testes.

---

## 🛣️ Próximas etapas

A evolução natural do projeto pode seguir esta ordem:

1. finalizar autorização por perfil;
2. alinhar documentação e endpoints ao comportamento real da API;
3. completar as operações de clientes e usuários;
4. associar o vendedor autenticado às vendas;
5. fortalecer tratamento de exceções e conflitos;
6. ampliar testes automatizados;
7. evoluir o módulo financeiro;
8. adicionar funcionalidades logísticas e fiscais futuras.

---

## 🎓 Contexto acadêmico

Projeto desenvolvido em **Java com Spring Boot**, relacionado às disciplinas de:

- **Sistemas Corporativos**;
- **Sistemas Web**.

O sistema foi estruturado com foco em aplicação prática de conceitos de desenvolvimento de APIs REST, arquitetura em camadas, persistência de dados, validação, segurança e regras de negócio.

---

## 👨‍💻 Tecnologias

| Tecnologia | Utilização |
| :--- | :--- |
| **Java 17** | Linguagem e plataforma principal configurada no projeto |
| **Spring Boot 3.2.5** | Framework principal |
| **Spring Web** | API REST |
| **Spring Security** | Segurança e autenticação |
| **JJWT 0.11.5** | JWT |
| **Spring Data JPA** | Persistência |
| **Hibernate** | ORM |
| **Bean Validation** | Validação de dados |
| **BCrypt** | Hash de senhas |
| **PostgreSQL** | Banco de dados |
| **Maven** | Gerenciamento e build |
| **Lombok** | Redução de código repetitivo em algumas classes |

---

## 📄 Licença

Consulte o arquivo `LICENSE` deste repositório para obter as informações de licença do projeto.
