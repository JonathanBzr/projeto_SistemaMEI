# Arquitetura

## Plataforma

- Java 17 e Spring Boot 3.2.5.
- Maven Wrapper para execução e build.
- Spring Web para endpoints REST; Spring Security para autenticação e autorização.
- Spring Data JPA e Hibernate para persistência.
- PostgreSQL nos profiles `dev` e `prod`; H2 em memória nos testes.
- Bean Validation para validação de DTOs.
- JWT via JJWT 0.11.5 e OAuth2 Client para login Google/OIDC.
- Interface HTML, CSS e JavaScript sem framework ou etapa de build documentada.

## Camadas e pacotes

O código Java está em `src/main/java/br/edu/ifrn/demo01/`.

| Pacote | Responsabilidade |
|---|---|
| `controller` | Mapeia as rotas HTTP, valida entradas com `@Valid`, aplica autorização por método e delega operações aos serviços. |
| `service` | Regras de negócio, transações e coordenação dos repositories. Inclui `AuthService`, `ItemService`, `ClienteService` e `VendaService`. |
| `repository` | Interfaces Spring Data JPA para persistência e consultas. |
| `dto` | Contratos de entrada e saída da API; mantém o transporte separado das entidades JPA. |
| `security` | `SecurityConfig`, `JwtService`, `JwtConfiguration`, conversor de principal, limitador de tentativas e fluxo OAuth2; configura Resource Server JWT e login Google. |
| `exception` | `RegraNegocioException`, `ErroResposta` e `GlobalExceptionHandler`, que padronizam erros de validação e regras de negócio. |
| `model` | Entidades persistidas e enumeração `Role`. |
| `config` | Configuração de inicialização, incluindo o `DataInitializer` para criar o primeiro usuário MEI quando não há usuários. |

Fluxo típico de uma chamada autenticada:

```text
Navegador -> Resource Server JWT -> Controller -> DTO/validação
          -> Service/transação -> Repository/JPA -> PostgreSQL
```

## Integração entre frontend e backend

O frontend está em `src/main/resources/static/` e é servido pelo Spring Boot. A cópia em `frontend/` contém os mesmos arquivos de interface. Não há compilação de frontend: as páginas carregam scripts JavaScript diretamente.

`api.js` centraliza chamadas `fetch`, seleciona a API local em `http://localhost:8080` quando a interface é servida em outra origem, envia o JWT como `Authorization: Bearer ...`, interpreta erros e aceita o recibo em texto simples. O token fica no `sessionStorage` da aba. O login Google inicia em `/oauth2/authorization/google`; seu retorno usa código temporário de uso único, trocado pelo JWT via API.

As páginas usam Font Awesome 6.5.1 a partir de CDN. O PDV obtém a lista de clientes através de `GET /api/clientes` e filtra no navegador por nome ou CPF/CNPJ; a busca da listagem de clientes também é local após carregar os dados.

## Limites conhecidos

- A camada JPA usa `@Version` em `Item`, mas não há handler específico de concorrência na camada global de exceções.
- A aplicação possui CORS configurado com padrão de origem amplo; revise-o antes de uma implantação pública.
- A documentação OpenAPI/Swagger não está configurada no `pom.xml`.
- O limite anual do MEI usado no serviço é um valor fixo no código, não uma configuração dinâmica.
