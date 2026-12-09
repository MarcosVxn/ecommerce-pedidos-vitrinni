# Vitrinni — Perfil do Projeto

![Capa](MEDIA/capa-portfolio.png)

> Material de apresentação (GitHub, LinkedIn, portfólio). Tudo aqui foi conferido no código, nos testes e
> numa execução local em 09/12/2026. Os detalhes técnicos estão nos outros arquivos desta pasta.

## Identificação

| | |
|---|---|
| **Nome oficial** | `ecommerce-pedidos-vitrinni` — “Sistema de Gestão de Pedidos — E-commerce” (título do README) |
| **Marca da interface** | Vitrinni |
| **Contexto** | Projeto integrador da UC Desenvolvimento Back-end — CST em Análise e Desenvolvimento de Sistemas, Faculdade de Tecnologia SENAI “Antonio Adolpho Lobbe”, turma CSTADS601 |
| **Período** | 07/08/2026 → 02/12/2026 (histórico do Git) |
| **Equipe** | Dupla: Marcos Vinicius e Mikael Levi |
| **Estágio** | Projeto acadêmico funcional: API, persistência, interface, testes e CI. Pagamento demonstrativo, sem autenticação. |

### Nomes alternativos para apresentação (o nome do repositório não muda)

1. **Vitrinni — Sistema de Gestão de Pedidos para E-commerce** (recomendado)
2. Vitrinni Orders — API de pedidos com domínio rico
3. Vitrinni: e-commerce com Spring Boot e React
4. Gestão de Pedidos Vitrinni — Java, Spring Boot e React

### Subtítulo

API REST em Java e Spring Boot com domínio rico e invariantes de pedido, estoque e pagamento —
consumida por uma loja e um painel administrativo em React.

### Descrição curta (portfólio, ~300 caracteres)

Sistema de pedidos para e-commerce: domínio em Java com regras de estoque, ciclo de vida do pedido e
pagamento polimórfico (Pix, boleto e cartão), exposto por uma API REST Spring Boot com PostgreSQL e
consumido por loja e painel em React. 68 testes automatizados e CI no GitHub Actions.

### “About” do repositório no GitHub (≤ 350 caracteres)

Sistema de gestão de pedidos para e-commerce. Java 25 + Spring Boot 3.5 + JPA/PostgreSQL, domínio rico
com regras de estoque, estados do pedido e pagamento (Pix, boleto, cartão). Loja e painel em React 19.
JUnit 5, Vitest e GitHub Actions.

Tópicos sugeridos: `java` `spring-boot` `jpa` `postgresql` `rest-api` `domain-model` `react` `vite`
`junit5` `github-actions` `ecommerce`

---

## Descrição completa (GitHub)

**Vitrinni** é um sistema de gestão de pedidos para e-commerce construído ao longo de um semestre, em
aulas que foram do modelo de domínio em Java puro até uma aplicação completa com API REST, banco de dados,
interface web, testes e pipeline de integração contínua.

O centro do projeto é o **modelo de domínio**. As regras de negócio vivem nos próprios objetos: um
`Produto` não aceita preço zero nem estoque negativo, um `Pedido` só muda enquanto está `ABERTO`, incluir
um item baixa o estoque e cancelar devolve, e o pagamento só é aceito com valor exatamente igual ao total.
Construtores e setters validam tudo, de modo que nenhum objeto existe em estado inválido. As formas de
pagamento formam uma hierarquia selada (`sealed`) — Pix, Boleto e Cartão de Crédito — e a aprovação é
delegada a um `AutorizadorPagamento`, uma interface funcional que permite trocar a regra sem tocar no
domínio.

Em volta do domínio há uma **API REST em Spring Boot** organizada em camadas: controllers finos, DTOs em
`record` com Bean Validation, services transacionais e repositórios Spring Data JPA. Um
`GlobalExceptionHandler` converte as exceções do domínio em respostas padronizadas (400, 404, 409). O
esquema PostgreSQL repete as regras com `CHECK`, `UNIQUE` e chaves estrangeiras.

A **interface React** tem duas áreas: a loja (catálogo, detalhe, carrinho, checkout e acompanhamento do
pedido) e o painel administrativo (pedidos, produtos e clientes). Toda chamada HTTP passa por um único
cliente que traduz os erros da API em mensagens e destaques por campo.

**Qualidade:** 53 testes no backend (domínio, serviços, JPA com H2 e contrato HTTP com MockMvc) e 15 no
frontend (Vitest), executados no GitHub Actions a cada push e pull request, com relatório de cobertura
JaCoCo. O deploy está configurado para Render (Docker + PostgreSQL) e Vercel.

**Tecnologias:** Java 25 · Spring Boot 3.5 · Spring Data JPA / Hibernate · PostgreSQL · Maven · JUnit 5 ·
Mockito · JaCoCo · React 19 · React Router 7 · Vite · Bootstrap 5 · Vitest · Docker · GitHub Actions.

---

## Texto para publicação no LinkedIn (feed)

> Para um post, não para a seção de projetos (essa está no fim do documento).

Encerrei o semestre com um projeto do qual gosto muito: o **Vitrinni**, um sistema de gestão de pedidos
para e-commerce.

Ele começou como algumas classes Java numa aula de orientação a objetos e terminou como uma API REST com
Spring Boot e PostgreSQL, uma loja e um painel em React, 68 testes automatizados e CI no GitHub Actions.

O que mais me ensinou foi o modelo de domínio. Em vez de deixar as regras espalhadas em controllers, elas
ficam nos próprios objetos:
→ um pedido só muda enquanto está ABERTO; pago ou cancelado, ele trava
→ incluir item reserva estoque; cancelar devolve
→ pagamento só passa com valor exatamente igual ao total (BigDecimal, nada de double)
→ Pix, boleto e cartão formam uma hierarquia selada, com a aprovação desacoplada por uma interface funcional

Assim, a API, os testes e a interface confiam no mesmo lugar para decidir o que é válido.

Próximos passos: persistir o pagamento, adicionar autenticação e controle de concorrência no estoque.

#Java #SpringBoot #React #BackEnd #DesenvolvimentoDeSoftware #ADS

---

## Problema

Uma loja virtual precisa registrar produtos, clientes e pedidos sem perder a consistência entre eles:
não vender sem estoque, não alterar um pedido já pago, não aceitar pagamento com valor errado e devolver o
estoque quando um pedido é cancelado. Quando essas regras ficam espalhadas pela aplicação, cada tela ou
endpoint novo é uma chance de quebrá-las.

## Objetivo

Construir um sistema de pedidos em que as regras de negócio fiquem concentradas e protegidas no modelo de
domínio, e expô-lo por uma API REST testada, persistida em banco relacional e consumida por uma interface
web — passando, aula a aula, por orientação a objetos, exceções, testes, persistência, Spring Boot, API e
CI/CD.

## Principais funcionalidades (confirmadas em execução)

- **Produtos:** cadastro, edição, busca por nome, inativação lógica (some da loja, mas continua referenciado
  pelos pedidos), imagem opcional por URL http(s).
- **Clientes:** cadastro com endereço embutido, edição completa, alteração só do e-mail (`PATCH`), exclusão.
- **Pedidos:** criação, inclusão de itens com reserva de estoque, total calculado pelo domínio, filtro por
  situação ou cliente, cancelamento com devolução de estoque.
- **Pagamento:** Pix (CPF, CNPJ, e-mail, telefone), boleto (44 dígitos, vencimento futuro) e cartão
  (16 dígitos mascarados, bandeira, 1–12 parcelas). Aprovação demonstrativa.
- **Loja:** catálogo, detalhe, carrinho local, checkout com escolha ou cadastro de cliente e página do pedido.
- **Painel:** listas e formulários de pedidos, produtos e clientes, com erros da API destacados por campo.

## Arquitetura (resumo)

![Arquitetura](MEDIA/diagrama-arquitetura.png)

Monorepo com `back-end/` (Spring Boot, camadas controller → DTO → service → domínio → repository) e
`frontend/` (React + Vite). O navegador chama apenas `/api`, encaminhado pelo proxy do Vite (dev) ou pela
rewrite da Vercel (deploy), o que dispensa CORS. Detalhes em [TECHNICAL_OVERVIEW.md](TECHNICAL_OVERVIEW.md).

## Tecnologias utilizadas

| Camada | Tecnologias confirmadas (pom.xml, package.json, workflows) |
|---|---|
| Linguagem | Java 25 (sealed classes, records, switch expressions) · JavaScript (ES modules, JSX) |
| Back-end | Spring Boot 3.5.16 (Web, Data JPA, Validation) · Hibernate · Maven |
| Banco | PostgreSQL (runtime) · H2 em modo PostgreSQL (testes) · `schema.sql` versionado |
| Testes | JUnit 5 · Mockito · AssertJ · MockMvc · JaCoCo 0.8.14 · Vitest 5 |
| Front-end | React 19 · React Router 7 · Vite 8 · Bootstrap 5 · Bootstrap Icons |
| Entrega | GitHub Actions · Docker (multi-stage) · Render (blueprint) · Vercel |

## Minha contribuição individual

Pelo histórico do Git, **todo o código-fonte** (back-end e front-end) foi commitado por mim; o colega
contribuiu com o README das aulas e com revisão/merge de pull requests. Quatro commits finais (interface
React, `imagemUrl`, deploy e favicon) registram coautoria de assistente de IA. Evidências e números em
[CONTRIBUTIONS.md](CONTRIBUTIONS.md).

## Competências demonstradas (resumo)

Orientação a objetos e encapsulamento · modelagem de domínio com invariantes · Spring Boot e APIs REST ·
JPA/Hibernate e SQL · validação em camadas · tratamento de exceções · testes unitários e de integração ·
arquitetura em camadas · CI/CD e Docker · Git com branches, issues e pull requests. Evidências por arquivo
em [COMPETENCIES.md](COMPETENCIES.md).

## Desafios de modelagem e desenvolvimento

1. **Dinheiro sem erro de arredondamento.** O preço migrou de `double` para `BigDecimal` (commit
   `34d72b9`), e a comparação de pagamento usa `compareTo`, não `equals`, para que `469.7` e `469.70`
   sejam iguais.
2. **Estoque como efeito colateral do pedido.** Incluir item baixa o estoque, remover ou cancelar devolve.
   A baixa acontece só depois de o item ser validado, e uma falha não altera o saldo (testado).
3. **Máquina de estados do pedido.** `ABERTO → PAGO | CANCELADO`, com estados finais que bloqueiam qualquer
   operação, centralizada em `validarPedidoAberto()` e `validarMudancaSituacao()`.
4. **Ordem das validações no pagamento.** O valor é conferido antes de chamar o autorizador, então um valor
   divergente nunca chega a ser “autorizado” (há teste verificando que o autorizador não é chamado).
5. **Encapsulamento compatível com JPA.** Construtores `protected` para o Hibernate, setters privados nos
   campos imutáveis (`numero`, itens), `getItens()` devolvendo cópia imutável e `associarPedido()` com
   visibilidade de pacote.
6. **Herança fechada.** `Pessoa` e `FormaPagamento` são `sealed`, deixando explícito quais subtipos existem.
7. **Fronteira API ↔ domínio.** DTOs `record` com `toDomain()`/`from()`, para que entidades JPA nunca sejam
   serializadas (há teste de contrato para isso) e o Bean Validation barre o básico antes do domínio.
8. **N+1 nas listagens.** `@EntityGraph` carrega pedido, itens e produtos numa consulta.

---

## Cadastro na seção “Projetos” do LinkedIn

Contagem feita por script (Python `len()` sobre o texto exato abaixo, em UTF-8, com quebras de linha `\n`
contadas como 1 caractere).

### 1. Nome do projeto — **83 / 255 caracteres**

```text
Vitrinni — Sistema de Gestão de Pedidos para E-commerce (Java, Spring Boot e React)
```

### 2. Descrição — **1.966 / 2.000 caracteres** (21 linhas; 1.986 se cada quebra contar como 2)

```text
Sistema de gestão de pedidos para e-commerce, desenvolvido na unidade curricular de Desenvolvimento Back-end do curso de Análise e Desenvolvimento de Sistemas (SENAI). Ao longo do semestre, o projeto evoluiu de um modelo de domínio em Java puro para uma API REST com Spring Boot e PostgreSQL, consumida por uma loja e um painel administrativo em React.

Funcionalidades:
• Produtos com preço em BigDecimal, controle de estoque, imagem opcional e inativação lógica
• Clientes com endereço e validação de CPF, e-mail, telefone, UF e CEP
• Pedidos com itens, cálculo de total, reserva de estoque ao incluir item e devolução no cancelamento
• Pagamento por Pix, boleto ou cartão de crédito, exigindo valor igual ao total do pedido
• Loja (catálogo, carrinho e checkout) e painel de pedidos, produtos e clientes

Destaques técnicos:
• Domínio rico: as regras ficam nos próprios objetos, construtores não aceitam estado inválido e a lista de itens do pedido é protegida contra alteração externa
• Ciclo de vida do pedido (ABERTO → PAGO ou CANCELADO), com bloqueio de alterações em pedidos encerrados
• Hierarquia selada de formas de pagamento (sealed classes) com autorizador desacoplado por interface funcional
• Camadas bem definidas: controllers, DTOs com Bean Validation, services transacionais e repositórios Spring Data JPA
• Erros tratados de forma centralizada, com respostas 400, 404 e 409 padronizadas
• 68 testes automatizados (JUnit 5, Mockito, MockMvc, H2 e Vitest) e integração contínua no GitHub Actions
• Deploy configurado com Docker no Render e front-end na Vercel

Tecnologias: Java 25, Spring Boot 3.5, Spring Data JPA, Hibernate, PostgreSQL, Maven, JUnit 5, JaCoCo, React 19, Vite, Bootstrap, Docker e GitHub Actions.

Projeto em dupla. Pelo histórico do repositório, implementei o código do back-end (domínio, regras de negócio, API, persistência e testes) e do front-end; a interface web e o deploy foram desenvolvidos com apoio de assistente de IA.
```

Imagem sugerida para a mídia do projeto: [`MEDIA/linkedin-projeto.png`](MEDIA/linkedin-projeto.png)
(1200 × 627). A última frase é uma escolha de transparência; se for alterada, recontar.

---

## Materiais visuais

| Arquivo | Conteúdo |
|---|---|
| `MEDIA/capa-portfolio.png` | Capa 1600 × 900 |
| `MEDIA/linkedin-projeto.png` | Imagem 1200 × 627 para LinkedIn |
| `MEDIA/diagrama-dominio.png` | Modelo de domínio (classes, relações, enums) |
| `MEDIA/diagrama-fluxo-pedido.png` | Estados do pedido e sequência de validação do pagamento |
| `MEDIA/diagrama-arquitetura.png` | Camadas, proxy, CI e deploy |
| `MEDIA/visuals.html` | Fonte editável das cinco imagens acima (`?b=capa`, `linkedin`, `dominio`, `fluxo`, `arquitetura`) |
| `MEDIA/SCREENSHOTS/01…11` | Telas reais da aplicação rodando localmente (ver lista abaixo) |

As capturas foram feitas com o backend real (JAR do projeto, banco H2 em memória em modo PostgreSQL) e o
frontend em `npm run dev`. Os dados de demonstração reproduzem `demo-data.sql` e foram inseridos pela
própria API. Pessoas e documentos são fictícios.

| Tela | Arquivo |
|---|---|
| Catálogo | `01-catalogo.png` |
| Detalhe do produto + item adicionado | `02-detalhe-produto.png` |
| Carrinho | `03-carrinho.png` |
| Checkout (cliente escolhido) | `04-checkout.png` |
| Pedido aberto + formulário de pagamento Pix | `05-pedido-aberto-pagamento.png` |
| Pedido pago | `06-pedido-pago.png` |
| Painel — lista de pedidos | `07-admin-pedidos.png` |
| Painel — pedido aberto, validação do cartão | `08-admin-pedido-validacao-cartao.png` |
| Painel — produtos | `09-admin-produtos.png` |
| Painel — cliente com erros 400 da API por campo | `10-admin-clientes-validacao.png` |
| Catálogo em tela estreita (500 px) | `11-catalogo-mobile.png` |
