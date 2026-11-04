# Documentação do Sistema MEI

Este diretório reúne a documentação técnica, operacional e de produto do Sistema MEI. Os guias técnicos descrevem o comportamento encontrado no código; requisitos ainda não implementados aparecem como planejamento, não como funcionalidades disponíveis.

## Guias

- [Arquitetura](Architecture.md) — camadas, pacotes e integração da interface com a API.
- [Segurança e RBAC](Security_and_RBAC.md) — JWT, Google OIDC, sessão e matriz de permissões.
- [Documentação da API](API_Documentation.md) — rotas, DTOs, validações e respostas HTTP.
- [Desenvolvimento e testes](Development_and_Tests.md) — ambiente, profiles e suíte automatizada.
- [Banco de dados e configuração](Database_and_Configuration.md) — PostgreSQL, variáveis de ambiente e cuidados com o script SQL.
- [Manual do usuário](User_Manual.md) — operações disponíveis na interface web.

## Documentos de produto e histórico

- [PRD](PRD.md) — requisitos do produto, com distinção entre implementado e planejado.
- [Histórias de usuário](user-stories.md) — backlog com estado verificado.
- [Relatório manual de DTOs e validações](relatorio-testes-dto.md) — registro histórico, não substitui os testes automatizados atuais.
- [Documentação completa legada](Documentacao_completa.md) e [arquitetura e pacotes legada](arquitetura-e-pacotes.md) — preservadas como referência histórica; podem conter detalhes superados pelos guias acima.
- [Script SQL legado](banco-de-dados.sql) — leia o aviso crítico em [Banco de dados e configuração](Database_and_Configuration.md) antes de qualquer execução.

## Visão geral

O Sistema MEI é uma aplicação Java 17 com Spring Boot 3.2.5. O backend oferece API REST com Spring Security, autenticação JWT e login Google via OAuth2/OIDC, persistência com Spring Data JPA e PostgreSQL, validação Bean Validation e perfis `ROLE_MEI` e `ROLE_VENDEDOR`.

A interface é implementada com HTML, CSS e JavaScript, servida pelo Spring Boot a partir de `src/main/resources/static/`. Também existe uma cópia em `frontend/`. Font Awesome é carregado por CDN. Os testes usam H2 em memória.

## Escopo implementado

O sistema oferece login/registro, gestão de itens, cadastro e consulta de clientes, registro e cancelamento de vendas, busca de clientes no PDV, emissão de recibos e consulta de faturamento por ano e mês opcional. O RBAC está aplicado nos endpoints.

Não há CRUD completo de clientes, gestão de usuários pela interface, endpoint dedicado de fluxo de caixa, nem OpenAPI/Swagger configurado. O controle otimista `@Version` está no item, mas não há tratamento específico documentado que converta conflito de concorrência em HTTP `409`.
