# Sistema MEI

Aplicação de gestão para Microempreendedores Individuais, composta por uma API REST em Java e uma interface web estática. O projeto oferece cadastro e consulta de clientes, gestão de itens, vendas, controle de estoque, recibos e consulta de faturamento.

## Estado atual

- Autenticação local com e-mail e senha, JWT e senhas protegidas com BCrypt.
- Login com Google por OAuth2/OIDC, seguido da emissão de um JWT próprio.
- Autorização por perfil (RBAC) para `ROLE_MEI` e `ROLE_VENDEDOR`.
- API REST com validação de entrada, persistência JPA e PostgreSQL.
- Interface HTML, CSS e JavaScript com Font Awesome via CDN.
- Testes automatizados para autorização, regras de itens e vendas.

O escopo implementado é mais limitado que alguns requisitos históricos: não há atualização/exclusão de clientes, gerenciamento de usuários, fluxo de caixa por período nem documentação Swagger no código atual.

## Tecnologias

Java 17, Spring Boot 3.2.5, Spring Web, Spring Security, Spring Data JPA, Hibernate, Bean Validation, JJWT 0.11.5, OAuth2 Client, PostgreSQL, H2 para testes e Maven Wrapper.

## Executar localmente

Pré-requisitos: Java 17, PostgreSQL disponível e credenciais OAuth2 do Google configuradas para a aplicação.

O profile padrão é `dev`; a aplicação espera o banco `sistema_mei` em `127.0.0.1:5432`. Configure as variáveis no PowerShell antes de iniciar (não armazene credenciais no repositório):

```powershell
$env:DB_URL = "jdbc:postgresql://127.0.0.1:5432/sistema_mei"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<senha-do-postgres>"
$env:GOOGLE_CLIENT_ID = "<client-id>"
$env:GOOGLE_CLIENT_SECRET = "<client-secret>"
.\mvnw.cmd spring-boot:run
```

O comando de inicialização é `.\mvnw.cmd spring-boot:run`. A interface é servida pelo próprio Spring Boot em `http://localhost:8080/`.

Para executar a suíte e empacotar o projeto:

```powershell
.\mvnw.cmd clean install
```

## Acesso local inicial

Quando o banco está vazio, o `DataInitializer` cria o usuário MEI local `admin@mei.local` com a senha inicial `admin123`. Use esses dados somente em ambiente local. O cadastro público pela tela cria usuários vendedores; não existe tela de administração de usuários.

## Documentação

Consulte o [índice da documentação](Docs/README.md) para arquitetura, segurança e RBAC, endpoints, configuração, testes e manual do usuário. Os documentos legados e requisitos planejados estão identificados como históricos ou futuros.

## Estrutura principal

```text
src/main/java/br/edu/ifrn/demo01/  API Spring Boot
src/main/resources/static/         Interface servida pela aplicação
src/test/java/                     Testes automatizados
frontend/                          Cópia dos arquivos da interface
Docs/                              Documentação técnica e de produto
```

## Atenção às credenciais

As credenciais OAuth2 e de banco devem ser fornecidas por variáveis de ambiente. Se credenciais reais tiverem sido commitadas anteriormente, remova-as do histórico apropriado e revogue/rotacione-as no provedor correspondente.
