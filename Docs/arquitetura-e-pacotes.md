# Estrutura do Projeto, Pacotes e Mapeamento de Classes

> **Documento legado, não atualizado para o estado atual do código.** Nomes de classes, configurações e regras podem estar desatualizados. Consulte [Architecture.md](Architecture.md), [Security_and_RBAC.md](Security_and_RBAC.md) e [API_Documentation.md](API_Documentation.md).

Este documento descreve a arquitetura detalhada do **Sistema MEI**, apresentando a responsabilidade de cada pacote, o papel de cada classe e as validações/regras de negócio aplicadas.

**Versão:** `2.1` — atualizado para refletir o código-fonte real.

---

## 📁 `security` & `config`
**Responsabilidade:** Controle de acesso, autenticação de usuários, autorização de rotas e configurações gerais de segurança da API.

* **`SecurityConfig`**:
  * Configura a cadeia de filtros de segurança (`SecurityFilterChain`).
  * Restringe a API a JWT, separa a sessão transitória OAuth2 e nega rotas não mapeadas.
  * Exige autenticação JWT para todos os demais endpoints em `/api/**`.
  * Desabilita CSRF para APIs stateless e configura política de sessão `STATELESS`.
* **`JwtTokenProvider` / `JwtUtil`**:
  * Gerador e validador de tokens JWT (JJWT `0.11.5`).
  * Valida assinatura, data de expiração e extrai `email`/claims do token.
* **`JwtAuthenticationFilter`**:
  * Intercepta todas as requisições HTTP (`OncePerRequestFilter`).
  * Extrai o token do cabeçalho `Authorization: Bearer <token>`, valida-o e registra a autenticação no `SecurityContextHolder`.
* **`UserDetailsServiceImpl`**:
  * Implementa `UserDetailsService` do Spring Security.
  * Busca o usuário no banco de dados via `UsuarioRepository` pelo campo `email`.

---

## 📁 `controller`
**Responsabilidade:** Camada de entrada REST. Mapeia as URLs, recebe e valida as requisições HTTP e devolve as respostas com os respectivos status.

* **`AuthController`** — `@RequestMapping("/api/auth")`
  * `POST /api/auth/login` — Recebe `LoginRequestDTO` (email + senha), autentica e retorna o token JWT. Acesso público.
  * `POST /api/auth/registrar` — Cadastra novos usuários. Recebe `RegisterRequestDTO` (nome + email + senha). Retorna `201 Created`.

* **`ClienteController`** — `@RequestMapping("/api/clientes")`
  * `POST /api/clientes` — Cadastra novo cliente (`@Valid ClienteRequestDTO`). Acesso: `ROLE_MEI`, `ROLE_VENDEDOR`. Retorna `201 Created`.
  * `GET /api/clientes` — Lista todos os clientes. Acesso: `ROLE_MEI`, `ROLE_VENDEDOR`.
  * `GET /api/clientes/{id}` — Busca cliente por ID. Acesso: `ROLE_MEI`, `ROLE_VENDEDOR`.

* **`ItemController`** — `@RequestMapping("/api/itens")`
  * `POST /api/itens` — Cadastra produto (`@Valid ItemRequestDTO`). Acesso: `ROLE_MEI`. Retorna `201 Created`.
  * `GET /api/itens` — Lista todos os itens ativos. Acesso: `ROLE_MEI`, `ROLE_VENDEDOR`.
  * `GET /api/itens/{id}` — Busca item por ID. Acesso: `ROLE_MEI`, `ROLE_VENDEDOR`.
  * `PUT /api/itens/{id}` — Atualiza dados e estoque de um item. Acesso: `ROLE_MEI`.
  * `DELETE /api/itens/{id}` — Desativa o item (soft-delete: `ativo = false`). Acesso: `ROLE_MEI`. Retorna `204 No Content`.

* **`VendaController`** — `@RequestMapping("/api/vendas")`
  * `POST /api/vendas` — Registra venda (`@Valid VendaRequestDTO`). Acesso: `ROLE_MEI`, `ROLE_VENDEDOR`. Retorna `201 Created`.
  * `GET /api/vendas` — Lista todas as vendas. Acesso: `ROLE_MEI`.
  * `PUT /api/vendas/{id}/cancelar` — Cancela a venda e restaura o estoque. Acesso: `ROLE_MEI`.
  * `GET /api/vendas/faturamento?ano=&mes=` — Relatório de faturamento. Parâmetro `mes` é opcional. Acesso: `ROLE_MEI`.
  * `GET /api/vendas/{id}/recibo` — Emite recibo em texto simples (`text/plain`). Acesso: `ROLE_MEI`, `ROLE_VENDEDOR`.

---

## 📁 `dto` (Data Transfer Objects)
**Responsabilidade:** Mapear e validar os dados de entrada/saída que transitam pela API, isolando o modelo JPA.

* **`LoginRequestDTO`** *(record)*:
  * `@NotBlank @Email String email`
  * `@NotBlank String senha`

* **`RegisterRequestDTO`** *(record)*:
  * `@NotBlank String nome`
  * `@NotBlank @Email String email`
  * `@NotBlank String senha`

* **`TokenResponseDTO`**:
  * Retorna o token JWT gerado após login ou registro.

* **`ClienteRequestDTO`** *(record)*:
  * `@NotBlank String nome`
  * `@NotBlank @Pattern(regexp = "^(\\d{11}|\\d{14})$") String cpfCnpj` — Aceita exatamente 11 dígitos (CPF) ou 14 dígitos (CNPJ), sem formatação.
  * `String telefone` — opcional
  * `String email` — opcional

* **`ClienteResponseDTO`**:
  * Retorna dados do cliente sem expor atributos internos.

* **`ItemRequestDTO`** *(record)*:
  * `@NotBlank String nome`
  * `@NotBlank String sku` — obrigatório e único
  * `@NotNull @Min(0) BigDecimal precoVenda` — deve ser ≥ 0
  * `@NotNull @Min(0) BigDecimal custo` — deve ser ≥ 0
  * `@NotNull @Min(0) Integer qtdEstoque` — deve ser ≥ 0

* **`ItemResponseDTO`**:
  * Retorna o produto com ID, nome, SKU, preço, custo e saldo de estoque.

* **`VendaRequestDTO`** *(record)*:
  * `Long clienteId` — opcional (venda de balcão sem identificação é permitida)
  * `@NotEmpty @Valid List<ItemVendaRequestDTO> itens`

* **`ItemVendaRequestDTO`** *(record)*:
  * `@NotNull Long itemId`
  * `@Min(value = 1) Integer quantidade` — mínimo de 1 unidade

* **`VendaResponseDTO`** *(record)*:
  * `Long id`, `Long clienteId`, `String nomeCliente`, `LocalDateTime dataHora`, `BigDecimal valorTotal`, `String status`, `List<ItemVendaResponseDTO> itens`
  * Quando não há cliente: `nomeCliente` retorna `"Cliente não identificado"`.

* **`ItemVendaResponseDTO`**:
  * Representa cada linha da venda com itemId, nomeItem, quantidade, precoVendido e subTotal.

* **`FaturamentoResponseDTO`** *(record)*:
  * `Integer ano`, `Integer mes`, `BigDecimal faturamentoTotal`, `Long quantidadeVendas`, `BigDecimal ticketMedio`, `BigDecimal limiteAnualMEI`, `BigDecimal percentualAtingidoMEI`

---

## 📁 `model`
**Responsabilidade:** Mapeamento objeto-relacional (JPA/Hibernate) das tabelas do banco de dados.

* **`Usuario`** — tabela `tb_usuario`:
  * `Long id` (PK, auto-gerado)
  * `String nome` — obrigatório
  * `String email` — único, usado como credencial de login
  * `String senha` — hash BCrypt, nunca texto puro
  * `Role role` — enum `ROLE_MEI` ou `ROLE_VENDEDOR`, padrão `ROLE_VENDEDOR`

* **`Cliente`** — tabela `tb_cliente`:
  * `Long id`, `String nome`, `String cpfCnpj` (único), `String telefone`, `String email`
  * Anotações Lombok: `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`

* **`Item`** — tabela `tb_item`:
  * `Long id`, `String nome`, `String sku`, `BigDecimal precoVenda`, `BigDecimal custo`, `Integer qtdEstoque`
  * `Boolean ativo = true` — soft-delete
  * `@Version Long version` — controle de concorrência otimista (Hibernate)
  * Métodos auxiliares: `abaterEstoque(Integer)` e `devolverEstoque(Integer)`

* **`Venda`** — tabela `tb_venda`:
  * `Long id`, `LocalDateTime dataHora`, `BigDecimal valorTotal`, `String status`
  * `@ManyToOne Cliente cliente` — FK nullable (venda de balcão permitida)
  * `@OneToMany(cascade = ALL) List<ItemVenda> itens`
  * Status armazenado como `String`: `"REALIZADA"` ou `"CANCELADA"`
  * Anotações Lombok: `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`

* **`ItemVenda`** — tabela `tb_item_venda`:
  * `Long id`
  * `@ManyToOne Venda venda`
  * `@ManyToOne Item item`
  * `Integer quantidade`, `BigDecimal precoVendido`, `BigDecimal custoNoMomentoDaVenda`, `BigDecimal subTotal`
  * Anotações Lombok: `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`

* **`Role`** *(enum)*:
  * `ROLE_MEI`
  * `ROLE_VENDEDOR`

---

## 📁 `service`
**Responsabilidade:** Regras de negócio, transações (`@Transactional`) e orquestração entre controllers e repositories.

* **`AuthService`**:
  * `registrar(RegisterRequestDTO)` — criptografa a senha com BCrypt e persiste o usuário; retorna JWT.
  * `login(LoginRequestDTO)` — valida e-mail e senha; gera e retorna JWT.

* **`ClienteService`**:
  * `criar(ClienteRequestDTO)` — verifica unicidade do `cpfCnpj` antes de salvar.
  * `listarTodos()` — retorna todos os clientes.
  * `buscarPorId(Long)` — lança exceção se não encontrado.

* **`ItemService`**:
  * `cadastrar(ItemRequestDTO)` — persiste novo item.
  * `listarTodos()` — retorna apenas itens com `ativo = true`.
  * `buscarPorId(Long)` — lança exceção se não encontrado.
  * `atualizar(Long, ItemRequestDTO)` — atualiza dados do item.
  * `desativar(Long)` — soft-delete: define `ativo = false`.

* **`VendaService`**:
  * `registrarVenda(VendaRequestDTO)`:
    1. Valida existência de cada `itemId`.
    2. Verifica `qtdEstoque >= quantidadeSolicitada`; lança `RegraNegocioException` se insuficiente.
    3. Calcula `subTotal = quantidade × precoVenda` e soma o `valorTotal`.
    4. Persiste a venda e abate o estoque dentro da mesma transação.
  * `listarTodas()` — retorna todas as vendas.
  * `cancelarVenda(Long)`:
    1. Localiza a venda.
    2. Verifica se já está `"CANCELADA"`; lança `RegraNegocioException` se sim.
    3. Altera status para `"CANCELADA"` e restaura estoque de cada item.
  * `obterRelatorioFaturamento(int ano, Integer mes)` — filtra vendas `"REALIZADA"` por ano/mês e calcula totais, ticket médio e percentual do limite MEI.
  * `gerarRecibo(Long)` — retorna representação textual da venda.

---

## 📁 `repository`
**Responsabilidade:** Interfaces Spring Data JPA para operações de persistência e consultas.

* **`UsuarioRepository`**: `findByEmail(String email)`.
* **`ClienteRepository`**: `existsByCpfCnpj(String)`, `findByCpfCnpj(String)`.
* **`ItemRepository`**: `findBySku(String sku)`, `findByAtivoTrue()`.
* **`VendaRepository`**: consultas por intervalo de datas e status para cálculo de faturamento.

---

## 📁 `exception`
**Responsabilidade:** Tratamento centralizado de exceções.

* **`RegraNegocioException`**: exceção runtime para violações de regras de negócio (estoque insuficiente, cancelamento duplicado, recurso não encontrado).
* **`GlobalExceptionHandler`** (`@RestControllerAdvice`):
  * `MethodArgumentNotValidException` → `400 Bad Request`
  * `RegraNegocioException` → `400 Bad Request`
* **`ErroResposta`** *(record)*:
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

## Banco de Dados

O script completo de criação do banco está em `Docs/banco-de-dados.sql`.

| Perfil  | Banco      | DDL auto    | Finalidade                        |
|---------|------------|-------------|-----------------------------------|
| `dev`   | PostgreSQL | `update`    | Desenvolvimento local             |
| `test`  | H2         | (automático)| Testes automatizados em memória   |
| `prod`  | PostgreSQL | `update`    | Produção via variáveis de ambiente|

Configuração de desenvolvimento (valores padrão):
```
DB_URL      → jdbc:postgresql://localhost:5432/sistema_mei
DB_USERNAME → postgres
DB_PASSWORD → (vazio)
```
