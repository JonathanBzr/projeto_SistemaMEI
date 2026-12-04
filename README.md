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

## Guia de Apresentação do Código

### Papel das camadas

- **Controller:** recebe requisições HTTP, usa DTOs e `@Valid` para validar os dados, verifica autorização e chama o Service. Não contém as regras principais do negócio.
- **DTO:** define o contrato da API de entrada e saída. Evita expor diretamente entidades JPA e protege a apresentação de detalhes internos do banco.
- **Service:** concentra as regras de negócio, orquestra os repositories e marca operações transacionais com `@Transactional`. É a camada consultada pelo Controller.
- **Repository:** interface Spring Data JPA que realiza consultas e persistência das entidades por meio de métodos derivados e consultas declaradas.
- **Model:** representa as entidades JPA, seus relacionamentos e, quando necessário, operações simples do domínio.
- **Security:** `SecurityFilter` e `JwtService` autenticam as requisições; `SecurityConfig` define as regras de acesso às rotas.

### Funções importantes

- **`ClienteService.criar`:** verifica se o CPF/CNPJ já existe e, em caso negativo, cria e salva o cliente. Erros de regra usam `RegraNegocioException`.
- **`VendaService.registrarVenda`:** valida cliente e itens, verifica estoque, calcula subtotais e total, abate o estoque e persiste a venda em uma transação.
- **`VendaService.cancelarVenda`:** busca a venda, impede novo cancelamento, devolve o estoque dos itens e altera o status para `CANCELADA`.
- **`SecurityFilter`:** lê o cabeçalho `Authorization: Bearer ...`, valida o JWT, encontra o usuário e restaura sua autenticação e perfil no `SecurityContext` da requisição.

### Fluxo quando "Finalizar Venda" é clicado

1. O JavaScript monta o `VendaRequestDTO` com cliente, itens e quantidades.
2. O frontend envia `POST /api/vendas` com o token JWT no cabeçalho `Authorization`.
3. O `SecurityFilter` valida o token e define o usuário autenticado.
4. O `VendaController` valida o DTO e delega a operação ao `VendaService`.
5. O `VendaService` confirma estoque e cliente, calcula valores e executa a baixa do estoque e a gravação da venda. O `@Transactional` mantém essas alterações consistentes.
6. Os repositories acessam o banco por JPA.
7. O service converte a entidade em `VendaResponseDTO`, e o controller devolve `201 Created` ao frontend.
8. Se houver erro de estoque, cliente ou cancelamento inválido, `RegraNegocioException` é tratada centralmente e o frontend mostra uma mensagem de erro.

## Atenção às credenciais

As credenciais OAuth2 e de banco devem ser fornecidas por variáveis de ambiente. Se credenciais reais tiverem sido commitadas anteriormente, remova-as do histórico apropriado e revogue/rotacione-as no provedor correspondente.
