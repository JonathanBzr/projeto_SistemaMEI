# Relatório de Testes dos DTOs e Validações — Sistema MEI

> **Registro manual histórico.** Os cenários e resultados abaixo foram executados anteriormente com ferramenta de requisição manual e não representam a suíte automatizada atual. Algumas validações e mensagens podem divergir do código vigente. Para executar e entender os testes atuais, consulte [Development_and_Tests.md](Development_and_Tests.md) e [API_Documentation.md](API_Documentation.md).

Este documento registra a execução e validação das regras de negócio, anotações do **Bean Validation** nos DTOs e a captura centralizada de exceções via `@RestControllerAdvice` no projeto Spring Boot.

---

## 1. Visão Geral das Implementações

Para garantir a integridade dos dados e a padronização das respostas de erro da API, foram integradas as seguintes camadas:

* **DTOs com Bean Validation:** Mapeamento e validação automática de dados de entrada (`@NotBlank`, `@NotNull`, `@Positive`, `@Min`, `@NotEmpty`, `@Valid`).
* **Exceção de Negócio (`RegraNegocioException`):** Lançada para falhas operacionais, como estoque insuficiente ou tentativa de re-cancelar venda.
* **Formatador de Resposta (`ErroResposta`):** Estrutura Record padronizada em JSON com `timestamp`, `status`, `erro`, `mensagem` e `detalhes`.
* **Tratador Global (`GlobalExceptionHandler`):** Captura `MethodArgumentNotValidException` e `RegraNegocioException`, devolvendo respostas HTTP **`400 Bad Request`**.

---

## 2. Ambiente de Execução dos Testes

* **Ferramenta de Requisição:** Thunder Client (Extensão VS Code)
* **Banco de Dados:** H2 Database (em memória)
* **Servidor Local:** Spring Boot na porta `8080`

---

## 3. Detalhamento dos Testes Realizados

### Teste 1: Cadastro de Item com Dados Inválidos (Bean Validation)

**Objetivo:** Validar a recusa de criação de produto quando campos obrigatórios estão em branco ou com valores fora dos limites numéricos permitidos.

**Endpoint:** `POST /api/itens`

**Requisição (JSON enviado):**

```json
{
  "nome": "",
  "sku": "TECL-01",
  "precoVenda": -50.00,
  "custo": 0,
  "qtdEstoque": -2
}
```

**Procedimento:** Envio de requisição `POST` com nome vazio (`""`), preço de venda negativo (`-50.00`) e quantidade em estoque negativa (`-2`).

**Resultado Obtido:** **`Status 400 Bad Request`**

**Resposta JSON:**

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

### Teste 2: Registro de Venda com Quantidade Inválida (Validação em Cascata `@Valid`)

**Objetivo:** Verificar se a anotação `@Valid` na lista interna de itens do `VendaRequestDTO` bloqueia quantidades nulas ou menores que 1.

**Endpoint:** `POST /api/vendas`

**Requisição (JSON enviado):**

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

**Procedimento:** Envio de requisição `POST` para registrar venda informando quantidade zerada (`0`).

**Resultado Obtido:** **`Status 400 Bad Request`**

**Resposta JSON:**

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

### Teste 3: Venda com Estoque Insuficiente (Regra de Negócio)

**Objetivo:** Garantir que o sistema impeça a venda de um item cuja quantidade solicitada seja maior do que a disponível em estoque.

**Pré-requisito:** Item `"Mouse Gamer"` cadastrado previamente com `qtdEstoque: 5`.

**Endpoint:** `POST /api/vendas`

**Requisição (JSON enviado):**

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

**Procedimento:** Solicitada a venda de 10 unidades para um produto que possuía apenas 5 em estoque.

**Resultado Obtido:** **`Status 400 Bad Request`**

**Resposta JSON:**

```json
{
  "timestamp": "2026-09-22T23:53:58.825387400Z",
  "status": 400,
  "erro": "Regra de Negócio",
  "mensagem": "Estoque insuficiente para o item 'Mouse Gamer'. Disponível: 5",
  "detalhes": null
}
```

### Teste 4: Cancelamento de Venda e Restauração de Estoque

**Objetivo:** Confirmar se o cancelamento da venda altera o status para `"CANCELADA"` e devolve a quantidade dos itens ao estoque.

**Fluxo Executado:**

1. Cadastro de `"Teclado Mecânico"` com `qtdEstoque: 10`.
2. Registro de venda de 3 unidades (`POST /api/vendas`) → estoque reduzido para `7`.
3. Envio de requisição de cancelamento (`PUT /api/vendas/1/cancelar`).

**Endpoint de Cancelamento:** `PUT /api/vendas/1/cancelar`

**Resultado do Cancelamento:** **`Status 200 OK`**

**Resposta JSON:**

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

**Verificação de Estoque:** `GET /api/itens`

O campo `qtdEstoque` do item retornou para `10`, confirmando a recomposição automática do estoque.

---

## 4. Conclusão

Todos os testes planejados para os **DTOs**, **Bean Validation** e **Tratamento Global de Exceções** foram concluídos com **100% de aprovação**.

Os resultados demonstram que o sistema:

* Valida corretamente os dados recebidos pela API;
* Impede o cadastro de informações inválidas;
* Realiza validação em cascata utilizando `@Valid`;
* Impede vendas quando o estoque disponível é insuficiente;
* Centraliza o tratamento das exceções;
* Retorna respostas HTTP padronizadas;
* Permite o cancelamento de vendas;
* Restaura automaticamente o estoque após o cancelamento.

Dessa forma, a implementação apresenta um fluxo consistente de **validação, tratamento de erros e aplicação das regras de negócio**, contribuindo para a integridade e confiabilidade da API do Sistema MEI.
