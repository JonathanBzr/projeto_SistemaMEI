# User Stories — Sistema MEI

> Documento derivado do PRD (v1.2.0) contendo as histórias de usuário do MVP no formato:
> **Como um** [persona] · **Eu quero** [ação] · **Para que** [benefício]

---

## 🔐 Módulo: Autenticação

### US01 — Realizar Login
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** usuário do sistema (MEI ou Vendedor)
> **Eu quero** realizar login utilizando e-mail e senha
> **Para que** eu possa acessar as funcionalidades da API de forma segura e autenticada.

---

### US02 — Controlar Permissões por Perfil
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** MEI (administrador do negócio)
> **Eu quero** que o sistema controle o acesso aos endpoints de acordo com o perfil do usuário
> **Para que** vendedores não executem operações administrativas indevidas e a integridade das informações seja preservada.

---

### US14 — Tratar JWT Expirado
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** desenvolvedor responsável pela segurança da API
> **Eu quero** que tokens JWT expirados sejam detectados e rejeitados com `401 Unauthorized`
> **Para que** sessões inválidas não comprometam a segurança do sistema e o cliente receba um erro claro.

---

## 📦 Módulo: Produtos

### US03 — Gerenciar Produtos
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** MEI (proprietário do negócio)
> **Eu quero** cadastrar, consultar, atualizar e desativar produtos
> **Para que** eu mantenha um catálogo organizado, atualizado e coerente com a realidade do meu negócio.

---

## 👥 Módulo: Clientes

### US04 — Gerenciar Clientes
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** MEI ou Vendedor
> **Eu quero** cadastrar e consultar clientes
> **Para que** eu possa identificar compradores, vincular vendas e manter um histórico de relacionamento.

---

## 📊 Módulo: Estoque

### US05 — Consultar Estoque
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** MEI ou Vendedor
> **Eu quero** consultar a quantidade disponível de cada produto
> **Para que** eu saiba o que está disponível para venda antes de fechar um pedido.

---

### US06 — Atualizar Estoque
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** MEI
> **Eu quero** realizar ajustes manuais na quantidade em estoque
> **Para que** eu corrija divergências de inventário, registre entradas de mercadoria e mantenha o estoque fiel à realidade.

---

## 🛒 Módulo: Vendas

### US07 — Registrar Venda
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** MEI ou Vendedor
> **Eu quero** registrar uma venda contendo um ou mais itens, com cliente opcional
> **Para que** a operação comercial seja registrada de forma estruturada, com cálculos automáticos de subtotal e total.

---

### US08 — Validar Estoque na Venda
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** MEI
> **Eu quero** que o sistema bloqueie vendas quando não houver estoque suficiente
> **Para que** eu evite vender produtos indisponíveis e mantenha a consistência do inventário.

---

### US09 — Cancelar Venda
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** MEI
> **Eu quero** cancelar uma venda registrada
> **Para que** eu possa corrigir erros operacionais ou atender devoluções, mantendo o histórico consistente.

---

### US10 — Restaurar Estoque após Cancelamento
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** MEI
> **Eu quero** que o estoque seja automaticamente restaurado ao cancelar uma venda
> **Para que** as quantidades dos produtos voltem a ficar disponíveis para novas vendas sem necessidade de ajuste manual.

---

## 🧾 Módulo: Recibos

### US11 — Gerar Recibo
**Prioridade:** Should · **Status:** ✅ Concluído

> **Como um** MEI ou Vendedor
> **Eu quero** emitir um recibo simplificado de uma venda
> **Para que** o cliente tenha um comprovante da operação e o negócio mantenha o registro documental da transação.

---

## 💰 Módulo: Financeiro

### US12 — Consultar Fluxo de Caixa
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** MEI
> **Eu quero** consultar o total de vendas em um período informado
> **Para que** eu acompanhe as receitas geradas pelo negócio e apoie decisões financeiras básicas.

---

## 📈 Módulo: Controle MEI

### US13 — Consultar Faturamento
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** MEI
> **Eu quero** acompanhar o faturamento acumulado no período e o percentual utilizado do limite configurado
> **Para que** eu saiba quando estou me aproximando do teto de faturamento e possa agir antes de ultrapassá-lo.

---

## ⚠️ Módulo: Tratamento de Erros

### US15 — Padronizar Respostas de Exceção
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** desenvolvedor que consome a API
> **Eu quero** receber respostas de erro padronizadas com `timestamp`, `status`, `erro`, `mensagem` e `detalhes`
> **Para que** eu trate falhas de forma previsível e consistente em aplicações clientes.

---

## 🔄 Módulo: Concorrência

### US16 — Detectar Conflitos de Atualização
**Prioridade:** Must · **Status:** ✅ Concluído

> **Como um** MEI
> **Eu quero** que o sistema detecte alterações concorrentes no estoque e retorne `409 Conflict`
> **Para que** duas operações simultâneas não gerem inconsistências ou sobrescrevam dados uns dos outros.

---

## 📋 Resumo das User Stories

| ID | Módulo | Persona principal | Prioridade | Status |
|:--:|:--|:--|:--:|:--:|
| US01 | Auth | Usuário | Must | ✅ |
| US02 | Auth | MEI | Must | ✅ |
| US03 | Produtos | MEI | Must | ✅ |
| US04 | Clientes | MEI / Vendedor | Must | ✅ |
| US05 | Estoque | MEI / Vendedor | Must | ✅ |
| US06 | Estoque | MEI | Must | ✅ |
| US07 | Vendas | MEI / Vendedor | Must | ✅ |
| US08 | Vendas | MEI | Must | ✅ |
| US09 | Vendas | MEI | Must | ✅ |
| US10 | Vendas | MEI | Must | ✅ |
| US11 | Recibos | MEI / Vendedor | Should | ✅ |
| US12 | Financeiro | MEI | Must | ✅ |
| US13 | MEI | MEI | Must | ✅ |
| US14 | Segurança | Desenvolvedor | Must | ✅ |
| US15 | Erros | Desenvolvedor | Must | ✅ |
| US16 | Concorrência | MEI | Must | ✅ |

---

## 🧭 Personas Utilizadas

| Persona | Descrição |
|:--|:--|
| **MEI** | Proprietário/administrador do negócio, com acesso completo às funcionalidades. |
| **Vendedor** | Usuário responsável pelas operações de venda e consulta. |
| **Usuário** | Genérico — qualquer pessoa autenticada no sistema (MEI ou Vendedor). |
| **Desenvolvedor** | Consumidor técnico da API (clientes web/mobile/integrações). |
