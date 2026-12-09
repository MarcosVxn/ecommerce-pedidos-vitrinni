# Contribuições

> Baseado só no que o Git registra (autoria de commits, `git blame`, merges e trailers `Co-Authored-By`).
> Commits não mostram programação em par nem decisões tomadas em aula; onde o histórico não basta para
> afirmar algo, isso está dito.

## Identidades consideradas

O autor do projeto aparece com três identidades, todas tratadas como a mesma pessoa: `MarcosVxn`,
`Marcos` e `MARCOS VINÍCIUS OLIVEIRA RIOS`. O colega aparece como `MikaelLevi` / `Mikael Henrik Levi`.

## Números

| Indicador | Marcos | Mikael Levi | Outros |
|---|---:|---:|---|
| Commits sem merge (61 no total) | 56 | 5 | — |
| Linhas atuais em `back-end/.../src` (`git blame`) | 4.867 (100%) | 0 | — |
| Linhas atuais em `frontend/src` (`git blame`) | 2.153 (100%) | 0 | — |
| Linhas atuais no `README.md` | 137 | 87 | — |
| Merges de pull request | 11 | 2 | 1 (`copilot-swe-agent[bot]`, merge da `main` numa branch) |

Todos os 5 commits do colega alteram apenas o `README.md`.

## Contribuição identificável — Marcos

Comprovada por commits próprios, com referência às issues do projeto (#30–#58):

- **Modelo de domínio (set.–out./2026):** estrutura de `Pedido`, validações de `Pessoa` e `Cliente`,
  encapsulamento da lista de itens, migração de preço de `double` para `BigDecimal`, enum de situação do
  pedido, hierarquia `FormaPagamento` → `CartaoCredito`, `Boleto`, `Pix`, `Funcionario`, `Endereco`.
- **Regras de negócio (out./2026):** composição `Pedido`–`ItemPedido`, cliente obrigatório, pagamento no
  pedido, bloqueio de pedido vazio, cálculo do total, transições de estado.
- **Exceções de domínio:** `ECommerceException` e subclasses; tratamento de estoque insuficiente e de
  pagamento recusado (#54–#58).
- **Testes:** testes de integridade, formas de pagamento e integração das classes (#48, #51, #52); suíte
  JUnit 5 atual.
- **API e persistência (nov./2026, `f46a90b`):** Spring Boot, JPA, repositórios, services, controllers,
  DTOs, `GlobalExceptionHandler`, `schema.sql`, testes de repositório e de contrato HTTP, CI.
- **Front-end, imagem do produto, deploy e favicon (02/12/2026):** ver a seção sobre IA abaixo.
- **Organização:** branches `feature/*`, pull requests e mensagens no padrão Conventional Commits (43 dos
  61 commits).

## Contribuição do colega — Mikael Levi

- Redação e atualização do `README.md`: descrição do desafio, conceitos de POO por aula, módulo de
  pagamento, tratamento de exceções e testes (commits `82d2af8`, `f421288`, `f2c7a92`, `d6aa94e`, `a713778`).
- Revisão e merge de pull requests (#61 e #87).
- O README o registra como “responsável do dia” nas aulas 01 e 04 a 10. O Git não mostra o que isso
  significou na prática (por exemplo, programação em par); esse papel **não** deve ser contado como
  autoria de código de nenhum dos dois.

## Uso de assistentes de IA registrado no histórico

Quatro commits de 02/12/2026, feitos por Marcos, trazem o trailer `Co-Authored-By` de um assistente de IA
(Claude):

| Commit | Conteúdo | Tamanho |
|---|---|---|
| `893fbf8` | Loja e painel administrativo (todo o `frontend/`) | 35 arquivos, +3.708 linhas |
| `a447788` | `imagemUrl` opcional no produto e logo oficial | 18 arquivos, +216 / −46 |
| `df2d682` | Deploy: Render, Vercel, Docker, dados de demonstração | 8 arquivos, +146 / −3 |
| `9c3dbd4` | Favicon e proxy da Vercel | 5 arquivos, +4 / −4 |

O commit da API REST (`f46a90b`) e todos os anteriores não têm esse registro. Recomenda-se citar o apoio de
IA ao apresentar a interface web e o deploy — a descrição para o LinkedIn em
[PROJECT_PROFILE.md](PROJECT_PROFILE.md) já faz isso.

## Como descrever a contribuição

**Formulação segura (comprovada pelo Git):**

> Projeto em dupla. Implementei o modelo de domínio, as regras de negócio, a API REST, a persistência e os
> testes; a interface React e o deploy foram desenvolvidos com apoio de assistente de IA. O colega cuidou da
> documentação das aulas no README e revisou pull requests.

**Evitar:** “desenvolvi sozinho”, “projeto em produção”, “integração com gateway de pagamento”, “sistema
com autenticação” — nada disso é sustentado pelo repositório.
