# Documentação da API

## Convenções

As rotas da API usam prefixos `/api`. Exceto autenticação/registro, exigem JWT:

```http
Authorization: Bearer <token>
Content-Type: application/json
```

Os exemplos de sucesso e as validações abaixo refletem os controllers e DTOs atuais. Não há configuração OpenAPI/Swagger no projeto.

## Autenticação

| Método | Endpoint | Acesso | Sucesso |
|---|---|---|---|
| `POST` | `/api/auth/registrar` | Público | `201 Created`, `TokenResponseDTO` |
| `POST` | `/api/auth/login` | Público | `200 OK`, `TokenResponseDTO` |

`RegisterRequestDTO`: `nome`, `email`, `senha` — nome, e-mail e senha obrigatórios; e-mail validado com `@Email`. O registro cria `ROLE_VENDEDOR`.

`LoginRequestDTO`: `email`, `senha` — ambos obrigatórios; e-mail validado com `@Email`.

`TokenResponseDTO`: `token`, `tipo` (valor `Bearer`).

O login Google é iniciado em `/oauth2/authorization/google`, fora do prefixo `/api`.

## Itens

| Método | Endpoint | Acesso | Sucesso |
|---|---|---|---|
| `POST` | `/api/itens` | MEI | `201 Created`, `ItemResponseDTO` |
| `GET` | `/api/itens` | MEI, Vendedor | `200 OK`, lista de itens ativos |
| `GET` | `/api/itens/{id}` | MEI, Vendedor | `200 OK`, `ItemResponseDTO` |
| `PUT` | `/api/itens/{id}` | MEI | `200 OK`, `ItemResponseDTO` |
| `DELETE` | `/api/itens/{id}` | MEI | `204 No Content` |

`ItemRequestDTO`: `nome`, `sku`, `precoVenda`, `custo`, `qtdEstoque`. Nome e SKU usam `@NotBlank`; preço, custo e quantidade usam `@NotNull` e `@Positive`. Portanto, zero é inválido para os três valores. O serviço também exige SKU único.

`ItemResponseDTO`: `id`, `nome`, `sku`, `precoVenda`, `custo`, `qtdEstoque`, `ativo`. A exclusão é lógica: o item é desativado.

## Clientes

| Método | Endpoint | Acesso | Sucesso |
|---|---|---|---|
| `POST` | `/api/clientes` | MEI, Vendedor | `201 Created`, `ClienteResponseDTO` |
| `GET` | `/api/clientes` | MEI, Vendedor | `200 OK`, lista de clientes |
| `GET` | `/api/clientes/{id}` | MEI, Vendedor | `200 OK`, `ClienteResponseDTO` |

Não existem rotas de atualização ou exclusão de clientes.

`ClienteRequestDTO`: `nome`, `cpfCnpj`, `telefone`, `email`. Nome e CPF/CNPJ são obrigatórios. CPF/CNPJ deve conter exatamente 11 ou 14 dígitos numéricos (`@Pattern`); telefone e e-mail são opcionais. Não há `@Email` aplicado ao campo de e-mail deste DTO. O serviço verifica unicidade do documento.

`ClienteResponseDTO`: `id`, `nome`, `cpfCnpj`, `telefone`, `email`.

## Vendas

| Método | Endpoint | Acesso | Sucesso |
|---|---|---|---|
| `POST` | `/api/vendas` | MEI, Vendedor | `201 Created`, `VendaResponseDTO` |
| `GET` | `/api/vendas/minhas` | Vendedor | `200 OK`, lista de vendas do vendedor autenticado |
| `GET` | `/api/vendas` | MEI | `200 OK`, lista de vendas |
| `PUT` | `/api/vendas/{id}/cancelar` | MEI | `200 OK`, venda atualizada |
| `GET` | `/api/vendas/faturamento?ano={ano}&mes={mes}` | MEI | `200 OK`, `FaturamentoResponseDTO` |
| `GET` | `/api/vendas/{id}/recibo` | MEI, Vendedor | `200 OK`, `text/plain` |

`ano` é obrigatório no relatório; `mes` é opcional.

`VendaRequestDTO`: `clienteId` opcional e `itens` obrigatório e não vazio (`@NotEmpty`, `@Valid`). Cada `ItemVendaRequestDTO` contém `itemId` obrigatório (`@NotNull`) e `quantidade` obrigatória e positiva (`@NotNull`, `@Positive`). O item deve existir, estar ativo e ter estoque suficiente.

`VendaResponseDTO`: `id`, `clienteId`, `nomeCliente`, `dataHora`, `valorTotal`, `status`, `itens`. Cada `ItemVendaResponseDTO` contém `itemId`, `nomeItem`, `quantidade`, `precoVendido`, `subTotal`.

`FaturamentoResponseDTO`: `ano`, `mes`, `faturamentoTotal`, `quantidadeVendas`, `ticketMedio`, `limiteAnualMEI`, `percentualAtingidoMEI`.

O registro baixa o estoque e preserva preço/custo capturados no momento da venda. O cancelamento muda o status para `CANCELADA` e restaura as quantidades; novo cancelamento é recusado.

## Erros e status HTTP

| Status | Uso documentado no comportamento atual |
|---|---|
| `200 OK` | Consulta, login, atualização e operações que retornam conteúdo. |
| `201 Created` | Registro de usuário, cliente, item ou venda. |
| `204 No Content` | Desativação de item. |
| `400 Bad Request` | DTO inválido ou `RegraNegocioException`, incluindo regras de negócio e recursos não encontrados lançados pelo serviço. |
| `401 Unauthorized` | Não autenticado ou token inválido/expirado. |
| `403 Forbidden` | Autenticado sem a role necessária. |

Validações e `RegraNegocioException` são retornadas pelo `GlobalExceptionHandler` no formato `timestamp`, `status`, `erro`, `mensagem` e `detalhes`. O handler atual não converte explicitamente conflitos de `@Version` para `409 Conflict`, nem define um tratamento específico de `404`.
