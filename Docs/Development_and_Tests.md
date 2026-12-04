# Desenvolvimento e testes

## Pré-requisitos

- Java 17.
- Maven Wrapper incluído no repositório (`mvnw.cmd` no Windows).
- PostgreSQL para execução local (`dev`).
- Client ID e client secret OAuth2 do Google para iniciar o profile `dev`.

## Executar no Windows

Defina as variáveis e inicie a aplicação em PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://127.0.0.1:5432/sistema_mei"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<senha-do-postgres>"
$env:JWT_SECRET = "<segredo-aleatorio-com-pelo-menos-32-bytes>"
$env:INITIAL_ADMIN_PASSWORD = "<senha-forte-para-o-primeiro-usuario-mei>"
$env:GOOGLE_CLIENT_ID = "<client-id>"
$env:GOOGLE_CLIENT_SECRET = "<client-secret>"
.\mvnw.cmd spring-boot:run
```

O comando de execução é `.\mvnw.cmd spring-boot:run`. O profile `dev` é o padrão. A interface é servida em `http://localhost:8080/`.

Para executar todos os testes e empacotar:

```powershell
.\mvnw.cmd clean install
```

Os testes de contexto e RBAC usam `@ActiveProfiles("test")`, H2 em memória e credenciais OAuth2 fictícias de teste configuradas em `application-test.properties`; não precisam de um PostgreSQL local ou conta Google.

Se a JVM de testes em fork falhar por limite de memória do ambiente, tente executar sem fork:

```powershell
.\mvnw.cmd clean install -DforkCount=0
```

## Profiles

| Profile | Banco | Uso |
|---|---|---|
| `dev` | PostgreSQL em `127.0.0.1:5432/sistema_mei` por padrão | Desenvolvimento local; `DB_URL` pode sobrescrever a URL. `DB_USERNAME` tem padrão `postgres`; `DB_PASSWORD` tem padrão vazio. |
| `prod` | PostgreSQL | Requer `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` no ambiente. |
| `test` | H2 em memória, schema recriado | Testes automatizados; configurações em `src/test/resources/application-test.properties`. |

Google OAuth2 usa `GOOGLE_CLIENT_ID` e `GOOGLE_CLIENT_SECRET` nos profiles não-test. `JWT_SECRET` é obrigatório em todos os profiles. `INITIAL_ADMIN_PASSWORD` só é obrigatório quando o banco ainda não contém usuários.

## Suíte automatizada

A suíte contém testes de serviço, segurança RBAC, sessão stateless, JWT expirado/inválido, CORS e integração do código OAuth2 de uso único.

| Classe | Quantidade | Cobertura principal |
|---|---:|---|
| `RbacAuthorizationTests` | 6 | Acesso por perfil, listagem de vendas do vendedor, restrição de role no registro e validações de autorização/itens. |
| `ItemServiceTests` | 3 | SKU duplicado, manutenção do próprio SKU e rejeição de SKU pertencente a outro item. |
| `VendaServiceTests` | 2 | Estoque insuficiente sem persistência, baixa/estorno e bloqueio de cancelamento duplicado. |
| `Demo01ApplicationTests` | 1 | Carregamento do contexto Spring. |

A contagem descreve os testes existentes, não uma afirmação de cobertura total. Não há testes automatizados específicos para login Google, todos os erros HTTP ou conflitos concorrentes `@Version`.

## Docker Compose (opcional)

O `docker-compose.yml` inicia PostgreSQL 16. Defina `POSTGRES_PASSWORD` no ambiente antes de iniciar o serviço; o arquivo não fornece senha padrão:

```powershell
$env:POSTGRES_PASSWORD = "<senha-do-postgres>"
docker compose up -d postgres
```

Configure o mesmo valor em `DB_PASSWORD` para a aplicação.
