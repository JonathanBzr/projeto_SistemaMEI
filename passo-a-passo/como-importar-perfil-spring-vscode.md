# Como importar o perfil `spring.code-profile` no VS Code

Este perfil (`spring`) configura o VS Code com o conjunto de extensões e ajustes
necessários para desenvolvimento Java/Spring Boot — exatamente o que vamos
usar no `projeto_SistemaMEI`.

## O que o perfil contém

**Configurações (settings):**
- Tema de ícones: `vscode-icons`
- `explorer.confirmDelete`: desativado (não pede confirmação ao deletar arquivos)
- `git.autofetch`: ativado
- `boot-java.rewrite.reconcile`: ativado (sugestões de refatoração do Spring Boot Tools)

**Extensões incluídas (16 no total):**

| Extensão | Função |
| :--- | :--- |
| Extension Pack for Java | Pacote base de suporte a Java |
| Language Support for Java(TM) by Red Hat | Language server (autocomplete, navegação) |
| Debugger for Java | Depuração de aplicações Java |
| Test Runner for Java | Execução de testes JUnit |
| Project Manager for Java | Gerenciamento de projetos Java |
| Maven for Java | Suporte a projetos Maven (usado no `demo.zip`) |
| Gradle for Java | Suporte a projetos Gradle |
| Spring Boot Extension Pack | Pacote com as ferramentas de Spring Boot |
| Spring Boot Tools | Autocomplete de `application.properties`, navegação entre beans |
| Spring Boot Dashboard | Painel para rodar/parar a aplicação Spring Boot |
| Spring Initializr Java Support | Criação de novos projetos Spring direto do VS Code |
| Lombok Annotations Support | Suporte ao Lombok (getters/setters automáticos) |
| Thunder Client | Cliente REST para testar os endpoints da API |
| IntelliCode | Sugestões de código com IA |
| IntelliCode API Usage Examples | Exemplos de uso de APIs via IntelliCode |
| vscode-icons | Ícones de arquivos/pastas no explorer |

---

## Passo a passo para importar

### Opção 1 — Importar pela interface do VS Code (recomendado)

1. Abra o VS Code.
2. Clique no ícone de **Perfil** no canto inferior esquerdo (ícone de pessoa) ou vá em
   `File > Preferences > Profiles > Import Profile...`
3. Selecione **"Import from a file..."**.
4. Navegue até o arquivo `spring.code-profile` e selecione-o.
5. O VS Code vai mostrar uma prévia com o nome do perfil (`spring`) e o que será
   importado (settings + extensões). Clique em **Import**.
6. Após importar, selecione o perfil `spring` no menu de perfis para ativá-lo.
7. Deixe o VS Code instalar as 16 extensões automaticamente (pode levar alguns minutos).

### Opção 2 — Via linha de comando

Se preferir, você pode abrir o VS Code já apontando para o arquivo de perfil:

```bash
code --profile "spring"
```

> Isso só funciona depois que o perfil já foi importado ao menos uma vez pela
> interface (Opção 1). O CLI não importa o arquivo `.code-profile` diretamente,
> apenas ativa um perfil já existente.

---

## Depois de importar

1. Abra a pasta do projeto (`demo/`, extraída do `demo.zip`) com
   `File > Open Folder...`.
2. Confirme que o perfil `spring` está ativo (aparece no canto inferior esquerdo).
3. Aguarde o Java Language Server indexar o projeto (ícone de carregamento na
   barra de status).
4. Abra o painel **Spring Boot Dashboard** (ícone na barra lateral) para rodar
   a aplicação com um clique, em vez de usar o terminal.
5. Use o **Thunder Client** para testar os endpoints da API conforme forem
   sendo criados (alternativa ao Postman, direto no VS Code).

---

## Observações

- O perfil desativa a confirmação de exclusão de arquivos no explorer
  (`explorer.confirmDelete: false`) — tome cuidado ao deletar arquivos pela
  interface, pois não haverá aviso.
- Como o `pom.xml` do projeto ainda não inclui o Lombok, a extensão
  **Lombok Annotations Support** só terá efeito depois que a dependência for
  adicionada (passo que veremos ao ajustar o `pom.xml`).
