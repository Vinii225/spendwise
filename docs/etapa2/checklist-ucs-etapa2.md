# Checklist de Casos de Uso — SpendWise (Etapa II)

> Fonte: [`projeto-spendwise.pdf`](../projeto-spendwise.pdf)
>
> Pontuação da etapa (Cronograma): UC23 + UC22 + UC24 + UC07 + UC08 + RNF 05 + RNF 07 + RNF 08 + RNF 09 = **100 pts** (+ UC09 opcional = **115 pts**)

## Status: Em andamento — ~50/100 pts garantidos

| Item | Pts | Status | O que falta |
| --- | --- | --- | --- |
| UC07 | 15 | Concluído | — |
| RNF 05 (PRG) | 10 | Concluído | — |
| RNF 07 (paginação) | 10 | Concluído | — |
| RNF 09 (autorização) | 10 | Parcial | Migrar checagem manual (`AuthInterceptor`/`validarAcesso`) para Spring Security; `SecurityConfig` hoje libera `anyRequest().permitAll()` e desabilita CSRF |
| UC24 | 10 | Parcial | Falta ação em `CorrentistaController`/`CorrentistaService` para o admin bloquear/desbloquear (campo e leitura já existem) |
| RNF 08 (autenticação) | 10 | Não implementado | Aplicar hash (ex. BCrypt) em `CorrentistaService.autenticar` e no cadastro — hoje compara senha em texto puro |
| UC22 | 10 | Não implementado | Criar `CategoriaController` + service + template de listagem (entidade/repository já existem) |
| UC23 | 10 | Não implementado | Criar `CategoriaController` + service + template de cadastro/edição |
| UC08 | 15 | Concluído | — |
| UC09 (opcional) | 15 | Não implementado | Criar endpoint, gráfico de linhas e controles de categorias; UC08 já está disponível como base |

**Ordem sugerida para o que ainda está pendente:** UC22 → UC23 (mesma base, desbloqueia CRUD de categoria) → UC24 (ação de bloqueio, pouco esforço) → RNF 08 (hash de senha, pouco esforço, risco de segurança) → RNF 09 (migração para Spring Security) → UC09 (opcional, bônus).

### Tarefas disponíveis no Kanban

As tarefas abaixo estão no backlog sem responsável definido e podem ser assumidas:

- **#5 — Setup — Layout base Thymeleaf + Bootstrap:** consolidar o layout visual compartilhado.
- **#22 — UC09 — Correntista consulta orçamento anual em forma de gráfico:** caso de uso opcional.
- **#30 — UC09 — Endpoint JSON do orçamento anual:** suporte de dados para o gráfico.
- **#31 — UC09 — Gráfico de linhas no front:** visualização das categorias por mês.
- **#32 — UC09 — Seletor de ano e toggle de categorias no gráfico:** filtros da visualização.

A tarefa **#6 — DevOps — Pipeline de CI com GitHub Actions** já foi implementada no workflow [`ci.yml`](../../.github/workflows/ci.yml), mas ainda precisa ter o status do Kanban sincronizado.

As tarefas **#17, #18, #19, #25 e #26** não foram consideradas disponíveis porque já estão atribuídas ou em andamento por outro integrante.

## Correntista

---

### UC07 — Correntista consulta extrato de conta

`15 pts`

- [x] Concluído — Responsável: Luana Gabriella

> **Arquivos:** `ContaExtratoController.java` (GET `/contas/{id}/extrato`, filtro por data inicial/final, default mês corrente), `templates/conta/extrato.html` (tabela com destaque/link para comentário).
>
> **Pré-condição**
>
> A conta deve existir e possuir transações.
>
> **Fluxo principal**
>
> 1. Correntista acessa a conta.
> 2. Correntista pede ao sistema para exibir o extrato da conta.
> 3. Sistema exibe o extrato do mês corrente na forma tabular, uma linha por transação, com destaque para as que possuem comentários (link para o texto do comentário).
> 4. Fim.
>
> **Fluxo alternativo**
>
> 1. Correntista indica data inicial e data final do período do extrato.
> 2. Sistema exibe o extrato do mesmo modo do fluxo principal.
> 3. Fim.
>
> **Pós-condição**
>
> Não há.

---

### UC08 — Correntista consulta orçamento anual

`15 pts`

- [x] Concluído — Responsável: Vinícius Ares

> **Arquivos:** `OrcamentoQuery.java` (agregação por categoria, mês e ano), `OrcamentoCategoriaResumo.java` (meses sem movimentação e total anual), `OrcamentoController.java` (consulta e seleção do ano), `templates/orcamento/list.html` (planilha) e `templates/fragments/navigation.html` (acesso pelo menu). Testes em `OrcamentoQueryTest.java`.
>
> **Pré-condição**
>
> A conta deve existir e possuir transações em pelo menos 1 dos meses do ano.
>
> **Fluxo principal**
>
> 1. Correntista acessa a opção para gerar o orçamento anual.
> 2. Sistema exibe o orçamento anual do ano corrente: planilha com categorias nas linhas e meses nas colunas. Cada célula soma os valores das transações daquela categoria naquele mês; uma coluna de total soma o ano inteiro. Categorias exibidas separadas por natureza (E, S, I nessa ordem), e dentro de cada natureza pelo campo `ordem`.
> 3. Correntista pode escolher outro ano em campo selecionável.
> 4. Sistema repete o passo 2 para o ano selecionado.
> 5. Fim.
>
> **Pós-condição**
>
> Nenhuma.

---

### UC09 — Correntista consulta orçamento anual em forma de gráfico

`15 pts` · opcional (para ninjas)

- [ ] Concluído — Responsável: ____________

> **Arquivos:** ainda não implementado. O trabalho está dividido nas issues #22, #30, #31 e #32 e pode reutilizar a consulta anual já implementada no UC08.
>
> **Pré-condição**
>
> A conta deve existir e possuir transações em pelo menos 1 dos meses do ano.
>
> **Fluxo principal**
>
> 1. Correntista acessa a opção para gerar o gráfico do orçamento anual.
> 2. Correntista seleciona o ano (corrente é o padrão).
> 3. Sistema exibe gráfico de linhas — cada linha é uma categoria; eixo Y é o valor da categoria no mês, eixo X são os meses.
> 4. Correntista pode ligar/desligar categorias no gráfico.
> 5. Fim.
>
> **Pós-condição**
>
> Não há.
>
> **Observação:** este caso de uso vale o dobro da pontuação do UC07 e não é obrigatório.

## Administrador

---

### UC22 — Administrador lista categorias

`10 pts`

- [ ] Concluído — Responsável: ____________

> **Arquivos:** parcial — `Categoria.java` (entidade) e `CategoriaRepository.java` existem, mas não há `CategoriaController`, service nem template.
>
> **Pré-condição**
>
> Nenhuma.
>
> **Fluxo principal**
>
> 1. Administrador pede listagem de categorias cadastradas.
> 2. Sistema exibe listagem em tabela.
> 3. Fim.
>
> **Pós-condição**
>
> Nenhuma.

---

### UC23 — Administrador cadastra/modifica categoria

`10 pts`

- [ ] Concluído — Responsável: ____________

> **Arquivos:** parcial — mesma base do UC22 (`Categoria.java`, `CategoriaRepository.java`); nenhum controller/service/template de categoria implementado.
>
> **Pré-condição**
>
> Para modificação, a categoria deve existir.
>
> **Fluxo principal**
>
> 1. Administrador acessa categorias cadastradas.
> 2. Administrador solicita cadastro de nova categoria.
> 3. Sistema apresenta formulário para coleta dos dados da categoria.
> 4. Administrador informa os dados e clica em "Salvar".
> 5. Sistema salva a nova categoria no banco.
> 6. Fim.
>
> **Fluxo alternativo**
>
> 1. Administrador solicita modificação de categoria existente.
> 2. Sistema apresenta formulário com os dados da categoria selecionada.
> 3. Administrador informa novos dados e clica em "Salvar".
> 4. Sistema atualiza a categoria.
> 5. Fim.
>
> **Pós-condição**
>
> Uma nova categoria é criada/modificada no sistema.

---

### UC24 — Administrador bloqueia correntista

`10 pts`

- [ ] Concluído — Responsável: Vinícius Ares (campo no model) / Athena22 (uso do campo) (parcial)

> **Arquivos:** `Correntista.java` (campo `bloqueado`, commit `108ddbe`, Vinícius Ares), `CorrentistaService.java` (`autenticar` impede login de bloqueado) e `templates/correntista/list.html` (exibe o status, somente leitura) — ambos do commit `571b00f`, Athena22.
>
> Falta: nenhuma ação em `CorrentistaController`/`CorrentistaService` para o administrador efetivamente bloquear/desbloquear — só existe a leitura do campo.
>
> **Pré-condição**
>
> Correntista deve existir.
>
> **Fluxo principal**
>
> 1. Administrador acessa a listagem de correntistas.
> 2. Administrador pede o bloqueio de um determinado correntista.
> 3. Sistema bloqueia o correntista.
> 4. Fim.
>
> **Pós-condição**
>
> Correntista bloqueado não pode mais usar o sistema.

## Requisitos não funcionais

- **RNF 05 (PRG):** implementado — todo POST bem-sucedido devolve `redirect:` (ver `AuthController`, `CadastroController`, `ContaController`, `CorrentistaController`, `TransacaoCriacaoController`, `TransacaoController`, `ComentarioCrudController`).
- **RNF 07 (paginação):** implementado — `ContaExtratoController.listarContas` e `CorrentistaController.listar` usam `Pageable`, refletindo no banco; testado em `PaginationTest.java`.
- **RNF 08 (autenticação):** não implementado — `CorrentistaService.autenticar` compara a senha em texto puro (`correntista.getSenha().equals(senha)`, sem hash). A coluna já é `varchar(255)` pra comportar um hash, mas nenhum algoritmo (BCrypt etc.) é aplicado nem no cadastro nem no login.
- **RNF 09 (autorização):** parcial — o controle de acesso funciona (via `AuthInterceptor` + checagens `validarAcesso` nos controllers de conta/transação/comentário), mas não usa o Spring Security pra isso: `SecurityConfig.java` libera `anyRequest().permitAll()` e desabilita CSRF, então toda a autorização é manual, fora do filtro de segurança.

## DevOps

- **Issue #6 (CI com GitHub Actions):** implementada — o workflow [`ci.yml`](../../.github/workflows/ci.yml) executa o build e os testes com Java 21 e PostgreSQL em pushes e pull requests para a `main`.
