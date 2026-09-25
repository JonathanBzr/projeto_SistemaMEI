# Estrutura do Projeto, Pacotes e Mapeamento de Classes

Este documento descreve a arquitetura detalhada do **Sistema MEI**, apresentando a responsabilidade de cada pacote, o papel de cada classe e as validações/regras de negócio aplicadas.

---

## 📁 `security` & `config`
**Responsabilidade:** Controle de acesso, autenticação de usuários, autorização de rotas e configurações gerais de segurança da API.

* **`SecurityConfig`**:
  * Configura a cadeia de filtros de segurança (`SecurityFilterChain`).
  * Libera rotas públicas (ex: `/api/auth/**`, `/h2-console/**`, Swagger).
  * Exige autenticação (`JWT`) para os demais endpoints da API (`/api/**`).
  * Desabilita CSRF para APIs Stateless e habilita política de sessão `STATELESS`.
* **`JwtTokenProvider` / `JwtUtil`**:
  * Gerador e validador de tokens JWT (JSON Web Token).
  * Valida a assinatura, data de expiração e extrai o `username`/claims do token.
* **`JwtAuthenticationFilter`**:
  * Intercepta todas as requisições HTTP (`OncePerRequestFilter`).
  * Extrai o token do cabeçalho `Authorization: Bearer <token>`, valida-o e registra a autenticação no `SecurityContextHolder`.
* **`UserDetailsServiceImpl`**:
  * Implementa `UserDetailsService` do Spring Security.
  * Busca o usuário no banco de dados via `UsuarioRepository` para o processo de login.

---

## 📁 `controller`
**Responsabilidade:** Camada de entrada REST. Mapeia as URLs, recebe e valida as requisições HTTP e devolve as respostas apropriadas com seus respectivos status (`200 OK`, `201 Created`, `400 Bad Request`, `401 Unauthorized`, `404 Not Found`).

* **`AuthController`**:
  * `POST /api/auth/login`: Recebe credenciais de acesso, executa a autenticação e retorna o Token JWT.
  * `POST /api/auth/register`: Cadastra novos usuários/operadores no sistema.
* **`ClienteController`**:
  * `POST /api/clientes`: Cadastra novo cliente (`@Valid @RequestBody ClienteRequestDTO`).
  * `GET /api/clientes`: Lista clientes cadastrados.
  * `GET /api/clientes/{id}`: Busca cliente por ID.
  * `PUT /api/clientes/{id}`: Atualiza dados do cliente.
* **`ItemController`**:
  * `POST /api/itens`: Cadastra produto/serviço no estoque (`@Valid @RequestBody ItemRequestDTO`).
  * `GET /api/itens`: Lista itens disponíveis.
  * `PUT /api/itens/{id}`: Atualiza dados e estoque de um item.
* **`VendaController`**:
  * `POST /api/vendas`: Registra uma nova venda (`@Valid @RequestBody VendaRequestDTO`).
  * `GET /api/vendas`: Lista vendas efetuadas.
  * `PUT /api/vendas/{id}/cancelar`: Executa o cancelamento da venda e restaura o estoque.

---

## 📁 `dto` (Data Transfer Objects)
**Responsabilidade:** Mapear e validar os dados de entrada/saída que transitam pela API, isolando o modelo de banco de dados (`model`).

* **`ClienteRequestDTO`**:
  * `@NotBlank`: Impede nome e CPF/CNPJ em branco.
  * `@CPF` / `@CNPJ` ou Regex: Garante padrão numérico de documento válido.
  * `@Email`: Valida formato de e-mail.
* **`ClienteResponseDTO`**:
  * Mapeia os dados do cliente para retorno seguro (sem expor atributos internos ou sensíveis).
* **`ItemRequestDTO`**:
  * `@NotBlank(message = "O nome é obrigatório")`: Valida preenchimento do nome do produto.
  * `@Positive(message = "O preço de venda deve ser maior que zero")`: Bloqueia preços zerados ou negativos.
  * `@PositiveOrZero`: Impede que quantidade em estoque ou custo sejam negativos.
* **`ItemResponseDTO`**:
  * Retorna o produto cadastrado com ID, SKU, preço e saldo de estoque formatado.
* **`VendaRequestDTO`**:
  * `@NotEmpty`: Exige que a venda contenha pelo menos 1 item na lista.
  * `@Valid`: Aciona a validação em cascata dos objetos internos (`ItemVendaDTO`).
* **`ItemVendaDTO`**:
  * `@NotNull`: Exige o ID do produto (`itemId`).
  * `@Min(value = 1, message = "A quantidade deve ser de no mínimo 1")`: Bloqueia vendas com quantidade zerada ou negativa.
* **`VendaResponseDTO` / `FaturamentoResponseDTO`**:
  * Retorna os detalhes da venda (ID, data/hora, valor total, status, itens) e resumos de faturamento para controle do teto MEI.

---

## 📁 `model`
**Responsabilidade:** Mapeamento objeto-relacional (JPA/Hibernate) das tabelas do banco de dados relacional.

* **`Usuario`**:
  * Mapeia a tabela `tb_usuario` (campos: `id`, `username`, `password` criptografado em BCrypt, `role`).
* **`Cliente`**:
  * Mapeia a tabela `tb_cliente`.
  * Restrição: `@Column(nullable = false, unique = true)` para CPF/CNPJ.
* **`Item`**:
  * Mapeia a tabela `tb_item` (produtos e serviços).
  * Contém campos como `nome`, `sku`, `precoVenda`, `custo` e `qtdEstoque`.
* **`Venda`**:
  * Mapeia a tabela `tb_venda`.
  * `@Enumerated(EnumType.STRING)` para o campo `StatusVenda` (`REALIZADA`, `CANCELADA`).
  * `@OneToMany(cascade = CascadeType.ALL)` relacionando com os itens vendidos.
* **`ItemVenda`**:
  * Mapeia a tabela associativa `tb_item_venda`.
  * `@ManyToOne` ligando a venda ao produto específico (`Item`), registrando a quantidade e o preço praticado no momento da venda.

---

## 📁 `service`
**Responsabilidade:** Implementar as regras de negócio, transações (`@Transactional`) e orquestrar as chamadas entre controllers e repositories.

* **`UsuarioService` / `AuthService`**:
  * Criptografa senhas com `PasswordEncoder` (BCrypt) antes do salvamento.
  * Valida credenciais e gera tokens de acesso.
* **`ClienteService`**:
  * Verifica se já existe cliente cadastrado com o mesmo CPF/CNPJ antes de salvar, lançando exceção caso duplicado.
* **`ItemService`**:
  * Gerencia o estoque.
  * Fornece métodos para dar baixa no estoque durante uma venda e reestabelecer o saldo em caso de cancelamento.
* **`VendaService`**:
  * **Validação de Estoque:** Checa se cada item possui `qtdEstoque >= quantidadeSolicitada`. Se insuficiente, interrompe a transação lançando `RegraNegocioException`.
  * **Cálculo de Totais:** Sumariza o valor total da venda multiplicando quantidade pelo preço unitário dos itens.
  * **Cancelamento de Venda:** Altera o status para `CANCELADA` e reverte os itens para o saldo do estoque.

---

## 📁 `repository`
**Responsabilidade:** Interface do Spring Data JPA (`JpaRepository`) para operações de persistência de dados e consultas SQL/JPQL.

* **`UsuarioRepository`**: `findByUsername(String username)`.
* **`ClienteRepository`**: `findByCpf(String cpf)`, `existsByCpf(String cpf)`.
* **`ItemRepository`**: `findBySku(String sku)`, consultas por nome ou filtro de estoque baixo.
* **`VendaRepository`**: Consultas de vendas por intervalo de datas para calcular faturamento acumulado.

---

## 📁 `exception`
**Responsabilidade:** Captura e tratamento centralizado de exceções na API.

* **`RegraNegocioException`**: Exceção personalizada (runtime) lançada quando uma regra de negócio é violada (ex: falta de estoque, tentativa de re-cancelar venda).
* **`GlobalExceptionHandler`**:
  * Anotado com `@RestControllerAdvice`.
  * `@ExceptionHandler(MethodArgumentNotValidException.class)`: Captura erros do Bean Validation e formata a resposta em `ErroResposta` com status HTTP `400 Bad Request`.
  * `@ExceptionHandler(RegraNegocioException.class)`: Captura exceções de negócio e devolve mensagem clara no JSON de resposta com status HTTP `400 Bad Request`.
* **`ErroResposta`**:
  * Record que define a estrutura JSON das respostas de erro (`timestamp`, `status`, `erro`, `mensagem`, `detalhes`).