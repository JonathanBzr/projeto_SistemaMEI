# Banco de dados e configuração

## PostgreSQL

Os profiles `dev` e `prod` utilizam PostgreSQL. O profile `dev` usa por padrão `jdbc:postgresql://127.0.0.1:5432/sistema_mei` e usuário `postgres`, mas exige senha via ambiente. O profile `prod` exige URL, usuário e senha externos. Em desenvolvimento, Hibernate usa `ddl-auto=update`; em produção usa `validate`, então as migrações do schema devem ser aplicadas antes de iniciar a aplicação.

| Variável | Uso |
|---|---|
| `DB_URL` | URL JDBC; no profile `dev`, tem padrão `jdbc:postgresql://127.0.0.1:5432/sistema_mei`; em `prod`, é obrigatória. |
| `DB_USERNAME` | Usuário do banco; no profile `dev`, tem padrão `postgres`; em `prod`, é obrigatório. |
| `DB_PASSWORD` | Senha do banco; `dev` permite valor vazio, `prod` exige valor. |
| `POSTGRES_PASSWORD` | Senha inicial para o serviço PostgreSQL do Docker Compose. |

Exemplo PowerShell para desenvolvimento:

```powershell
$env:DB_URL = "jdbc:postgresql://127.0.0.1:5432/sistema_mei"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<senha-local>"
```

## OAuth2 e JWT

Nos profiles `dev` e `prod`, o login Google exige:

```powershell
$env:GOOGLE_CLIENT_ID = "<client-id>"
$env:GOOGLE_CLIENT_SECRET = "<client-secret>"
```

Configure no cliente OAuth do Google o redirect URI local `http://localhost:8080/login/oauth2/code/google` e os URIs correspondentes aos ambientes implantados. O profile de teste usa credenciais fictícias isoladas.

`JWT_SECRET` é obrigatório em todos os ambientes e deve conter pelo menos 32 bytes aleatórios. `INITIAL_ADMIN_PASSWORD` é obrigatório somente ao inicializar um banco sem usuários; o inicializador falha explicitamente sem essa variável. Não comite, imprima ou inclua credenciais reais em exemplos ou logs. Se uma credencial tiver sido exposta anteriormente, revogue-a e gere outra.

## Profiles

- `dev`: PostgreSQL local e configurações de desenvolvimento.
- `prod`: PostgreSQL configurado por variáveis externas.
- `test`: H2 em memória, recriado durante os testes.

## Aviso crítico sobre o SQL legado

> **AVISO CRÍTICO — `Docs/banco-de-dados.sql` contém comandos `DROP TABLE ... CASCADE`. Executar o script pode apagar permanentemente as tabelas e os dados existentes. Não o execute em uma base com dados importantes nem como procedimento de atualização. Faça backup e revise o arquivo integralmente antes de qualquer uso.**

O script SQL é um artefato legado e não representa integralmente o modelo JPA atual (por exemplo, a entidade `Venda` possui associação com vendedor que não consta no script). Para inicialização local, prefira uma base descartável e a criação/atualização gerenciada pelo profile apropriado.

## Usuário inicial

`DataInitializer` cria o usuário MEI inicial usando `INITIAL_ADMIN_EMAIL` (padrão `admin@mei.local`) e `INITIAL_ADMIN_PASSWORD`. Forneça uma senha forte e única por ambiente. O script SQL legado contém outro seed, independente do inicializador, e não deve ser executado junto sem avaliar os efeitos.
