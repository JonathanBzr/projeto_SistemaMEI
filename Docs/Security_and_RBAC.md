# Segurança e RBAC

## Mecanismos

A aplicação usa Spring Security, senhas protegidas com BCrypt, JWT assinado com HS256 e login Google por OAuth2/OIDC. Os perfis de autorização são `ROLE_MEI` e `ROLE_VENDEDOR`.

## Login local com JWT

1. O cliente envia e-mail e senha para `POST /api/auth/login`.
2. `AuthService` procura o usuário e compara a senha com o hash BCrypt.
3. Em caso de sucesso, `JwtService` emite um JWT com e-mail como `subject`, a role como claim e data de expiração. A duração padrão configurada é 24 horas.
4. A resposta contém `token` e `tipo: "Bearer"`.
5. O cliente envia `Authorization: Bearer <token>` nas chamadas protegidas.
6. `SecurityFilter` valida o token, busca o usuário por e-mail, confirma que a role no token corresponde à role persistida e estabelece o contexto de segurança.

O registro em `POST /api/auth/registrar` cria usuário com `ROLE_VENDEDOR` e retorna um token. O endpoint não permite ao solicitante escolher uma role. Usuários MEI precisam ser provisionados fora do registro público.

## Login Google (OAuth2/OIDC)

1. A interface inicia o fluxo em `/oauth2/authorization/google`.
2. Spring Security realiza o fluxo OAuth2/OIDC com o Google; as credenciais do cliente são carregadas de `GOOGLE_CLIENT_ID` e `GOOGLE_CLIENT_SECRET`.
3. `OAuth2SuccessHandler` exige um principal OAuth2 e um e-mail. Procura o usuário local pelo e-mail; se não existir, cria um usuário vendedor com uma senha aleatória armazenada em BCrypt.
4. O handler emite um JWT próprio com `JwtService` e redireciona para `/index.html?token=...`.
5. O JavaScript da página lê o token, remove o parâmetro da URL com `history.replaceState`, salva a sessão no `localStorage` e abre o dashboard.

O login Google não torna o usuário MEI automaticamente. Se o e-mail já existir, a role local é mantida.

## Sessão `IF_REQUIRED`

`SecurityConfig` utiliza `SessionCreationPolicy.IF_REQUIRED`, não `STATELESS`. Essa política permite que Spring Security mantenha a sessão necessária ao estado transitório do fluxo OAuth2/OIDC (por exemplo, o pedido de autorização e sua validação no retorno). Para as chamadas REST após a autenticação, o frontend usa o JWT no header `Authorization`; não se deve descrever o sistema como exclusivamente stateless.

## Matriz de permissões aplicada

As regras abaixo refletem os `@PreAuthorize` atuais nos controllers:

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
| Emitir recibo | Sim | Sim |

Rotas da interface, `/api/auth/**`, `/oauth2/**`, `/login/**` e `/h2-console/**` são liberadas no filtro de URL conforme a configuração atual. As permissões de negócio nas rotas da API são aplicadas também por segurança de método.

## Respostas de segurança

- `401 Unauthorized`: chamada sem autenticação válida, token inválido ou expirado.
- `403 Forbidden`: usuário autenticado sem a authority exigida.
- Registro público cria apenas vendedor; o campo `role` enviado pelo cliente não altera o perfil atribuído pelo serviço.

## Configuração de segredos

Defina `GOOGLE_CLIENT_ID` e `GOOGLE_CLIENT_SECRET` no ambiente antes de iniciar os profiles `dev` ou `prod`. Defina também `JWT_SECRET` em ambientes não descartáveis; o código atual possui um valor padrão para `jwt.secret`, inadequado para produção. Nunca publique valores reais em arquivos ou logs. Se credenciais tiverem sido expostas anteriormente, revogue-as e emita novas no provedor.
