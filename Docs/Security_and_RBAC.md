# Segurança e RBAC

## Mecanismos

A aplicação usa Spring Security, senhas protegidas com BCrypt, JWT assinado com HS256 e login Google por OAuth2/OIDC. Os perfis de autorização são `ROLE_MEI` e `ROLE_VENDEDOR`.

## Login local com JWT

1. O cliente envia e-mail e senha para `POST /api/auth/login`.
2. `AuthenticationManager` autentica usando o `UsuarioDetailsService` e o hash BCrypt persistido.
3. `JwtService` emite um JWT com e-mail como `subject`, role e expiração configurável.
4. A resposta não é armazenável em cache; o cliente usa `Authorization: Bearer <token>` em rotas protegidas.
5. O Resource Server valida assinatura/expiração e o conversor confere a role atual do usuário no banco.

O registro em `POST /api/auth/registrar` exige senha com pelo menos 12 caracteres, cria usuário `ROLE_VENDEDOR` e retorna token. O endpoint não permite ao solicitante escolher uma role. Usuários MEI precisam ser provisionados fora do registro público.

## Login Google (OAuth2/OIDC)

1. A interface inicia o fluxo em `/oauth2/authorization/google`.
2. Spring Security mantém uma sessão transitória para validar o fluxo OAuth2; as credenciais do provedor vêm de `GOOGLE_CLIENT_ID` e `GOOGLE_CLIENT_SECRET`.
3. `OAuth2SuccessHandler` valida principal/e-mail, localiza ou cria usuário local e emite um código aleatório de uso único, válido por 60 segundos.
4. O código é enviado em um fragmento de URL (`#oauth_code=...`), que não é transmitido em requisições HTTP. O frontend remove o fragmento e troca o código em `POST /api/auth/oauth2/exchange`.
5. A resposta da troca entrega o JWT com `Cache-Control: no-store`; um segundo uso do código é rejeitado.

Os códigos temporários ficam em memória e funcionam em uma única instância. Em implantação com múltiplas réplicas, substitua esse armazenamento por Redis ou outro store compartilhado com consumo atômico.

## Cadeias de segurança e sessão

- `/api/**` usa `SessionCreationPolicy.STATELESS`, Resource Server JWT e não confia em `JSESSIONID`.
- A interface estática e o fluxo OAuth2 usam uma cadeia separada com `IF_REQUIRED` para a sessão transitória do provedor.
- Rotas fora dessas cadeias explicitamente permitidas são negadas. O console H2 permanece desabilitado e inacessível.
- A proteção de frame usa `SAMEORIGIN`; não é globalmente desabilitada.

## Limitação de tentativas

`AuthRateLimitFilter` limita por endereço remoto: 10 logins por 15 minutos, 5 cadastros por hora e 10 trocas OAuth2 por 15 minutos. O filtro é local ao processo; em produção com múltiplas instâncias, configure também limites compartilhados no gateway. Se houver proxy reverso, confie cabeçalhos de IP encaminhado somente após configurar proxies confiáveis.

## Matriz de permissões aplicada

| Operação | MEI | Vendedor |
|---|:---:|:---:|
| Registrar conta e autenticar (`/api/auth/**`) | Público | Público |
| Cadastrar item | Sim | Não |
| Listar e buscar item | Sim | Sim |
| Atualizar ou desativar item | Sim | Não |
| Criar, listar e buscar cliente | Sim | Sim |
| Registrar venda | Sim | Sim |
| Listar todas as vendas (`GET /api/vendas`) | Sim | Não |
| Listar próprias vendas (`GET /api/vendas/minhas`) | Não | Sim |
| Cancelar venda | Sim | Não |
| Consultar faturamento | Sim | Não |
| Emitir recibo | Sim, inclusive de qualquer vendedor | Apenas da própria venda |

As permissões são verificadas também por segurança de método. A autorização de objeto do recibo e a consulta de vendas próprias são aplicadas no serviço/repositório.

## Segredos e produção

Todos os perfis exigem `JWT_SECRET` com pelo menos 32 bytes; gere um valor aleatório exclusivo e nunca o versione. O perfil `test` usa uma chave fixa exclusiva para testes. Em produção, `ddl-auto=validate` requer que o esquema já tenha sido aplicado por um processo de migração; SQL detalhado está desativado.

O frontend mantém o access token em `sessionStorage` e migra/remove sessões legadas de `localStorage`; isso reduz a persistência após fechar a aba, mas JavaScript ainda pode ler o token. Uma vulnerabilidade XSS ainda pode expô-lo. Antes de uso com dados reais, adote CSP rigorosa e/ou migre a arquitetura para cookie `HttpOnly` com proteção CSRF.
