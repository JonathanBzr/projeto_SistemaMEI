# Manual do usuário

## Acessar o sistema

Abra `http://localhost:8080/` quando a aplicação estiver em execução.

- **Entrar:** informe e-mail e senha de uma conta cadastrada.
- **Entrar com o Google:** use o botão Google e conclua a autenticação no provedor. No retorno, o sistema cria uma conta vendedor caso o e-mail ainda não exista.
- **Criar conta:** o registro pela tela cria um usuário `ROLE_VENDEDOR`. A atribuição de MEI não é oferecida pelo cadastro público.

Em uma base vazia, o `DataInitializer` cria a conta MEI inicial usando `INITIAL_ADMIN_EMAIL` (padrão `admin@mei.local`) e `INITIAL_ADMIN_PASSWORD`. Configure uma senha forte antes da primeira inicialização; não há senha padrão.

## Cadastrar e manter produtos

1. Entre com uma conta MEI.
2. Abra a seção de itens/produtos e escolha a opção de novo item.
3. Informe nome, SKU, preço de venda, custo e quantidade em estoque.
4. Salve o cadastro. Preço, custo e estoque precisam ser maiores que zero; SKU deve ser único.
5. Na listagem, o MEI pode atualizar ou desativar um item. A desativação é lógica.

Vendedores podem consultar itens e estoques, mas não cadastrar, atualizar ou desativar produtos.

## Cadastrar e buscar clientes

Na seção **Clientes**, use **Novo cliente** e informe nome e CPF/CNPJ. O documento deve conter CPF com 11 ou CNPJ com 14 dígitos; a interface remove pontuação antes de enviar. Telefone e e-mail são opcionais.

A busca na lista de clientes filtra os clientes carregados. A tela permite consultar os dados de um cliente; atualização e exclusão não estão disponíveis.

## Registrar venda no PDV

1. Abra a seção de vendas/PDV.
2. Adicione produtos pela grade ou busque por nome/SKU. Itens sem estoque não podem ser adicionados.
3. Para associar um cliente, digite nome ou CPF/CNPJ no campo de busca e selecione um resultado. A associação do cliente é opcional.
4. Revise quantidades e total e confirme a venda.

O backend valida novamente o estoque, calcula os valores e reduz o saldo. Uma venda pode conter vários itens.

## Emitir recibo

Na tela de vendas, abra a venda e utilize a opção de recibo. O endpoint entrega o recibo como texto simples (`text/plain`), com informações da venda, cliente quando associado e itens.

## Cancelar venda

Com perfil MEI, abra o histórico/listagem de vendas e acione a opção de cancelamento da venda. O sistema altera o status para `CANCELADA` e devolve ao estoque as quantidades vendidas. Uma venda já cancelada não pode ser cancelada novamente.

Vendedores não têm permissão para cancelar vendas; também não podem consultar a lista geral de vendas. Podem consultar suas próprias vendas.

## Consultar faturamento

Com perfil MEI, abra a seção de faturamento, escolha ano e, opcionalmente, mês. O painel apresenta faturamento, quantidade de vendas, ticket médio e percentual do limite anual configurado no serviço.
