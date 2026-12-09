# Competências Demonstradas

Só entra aqui o que está **implementado e verificável** no repositório. Caminhos relativos a
`back-end/ecommerce-pedidos-vitrinni/src/main/java/com/ecommerce/pedidos/vitrinni/` quando não indicado.
No fim, o que foi apenas estudado ou planejado está separado.

## Java e orientação a objetos

| Competência | Evidência |
|---|---|
| Herança e classes abstratas | `Pessoa` → `Cliente`, `Funcionario`; `FormaPagamento` → `Pix`, `Boleto`, `CartaoCredito` |
| Herança fechada (Java 17+) | `sealed … permits` em `Pessoa` e `FormaPagamento`; subclasses `non-sealed` |
| Polimorfismo | `processar(AutorizadorPagamento)` e `getResumo()` sobrescritos por forma de pagamento; `getIdentificacao()` |
| Template method | `validarAutorizacao()` é `protected final` na base; as subclasses só implementam `processar` |
| Interface funcional e lambdas | `AutorizadorPagamento` (`@FunctionalInterface`), usado como `pagamento -> true` e mock nos testes |
| Fábrica estática | `CartaoCredito.criar(...)` com construtor `protected` |
| Recursos modernos | `record` nos DTOs, `switch` expression em `PagamentoRequest.toDomain()`, `List.copyOf`, `var` |
| `BigDecimal` para dinheiro | preços, totais e comparação por `compareTo` |

## Modelagem de domínio

| Competência | Evidência |
|---|---|
| Agregado com raiz | `Pedido` controla seus `ItemPedido` (criação, remoção, total) |
| Máquina de estados | `SituacaoPedido` + `validarPedidoAberto()` / `validarMudancaSituacao()` |
| Objeto de valor embutido | `Endereco` `@Embeddable` |
| Regras de estoque acopladas ao ciclo do pedido | `addItem` baixa, `removeItem`/`cancelarPedido` repõem |
| Preço histórico | `ItemPedido.preco` copiado do produto no momento da inclusão |
| Exclusão lógica | `Produto.ativo` + consultas `...AtivoTrue` |
| Documentação do modelo | `DiagramaDominio.png/.pdf` (equipe) e `showcase/DOMAIN_MODEL.md` |

## Encapsulamento

| Competência | Evidência |
|---|---|
| Estado sempre válido | todo construtor público passa pelos setters validadores |
| Imutabilidade seletiva | setters `private` para `numero`, cliente e data do pedido e para os campos do item |
| Coleção protegida | `Pedido.getItens()` devolve cópia imutável (testado em `PedidoTest`) |
| Visibilidade de pacote | `ItemPedido.associarPedido()` sem modificador |
| Compatibilidade com JPA | construtores `protected` sem argumentos só para o Hibernate |
| Dado sensível mascarado | número do cartão guardado como `**** **** **** 1234` |

## Programação back-end

| Competência | Evidência |
|---|---|
| Spring Boot 3.5 | `EcommercePedidosVitrinniApplication`, starters web, data-jpa e validation |
| Injeção de dependência por construtor | controllers e services |
| Transações declarativas | `@Transactional`, `readOnly = true` nas leituras, `rollbackFor = Exception.class` no pagamento |
| Configuração externalizada | `application.properties` com `${DB_HOST:…}`; perfis `dev`, `demo`, `test` |
| Logging | `Logger` SLF4J no handler de erros (pilha só no log) |

## APIs REST

| Competência | Evidência |
|---|---|
| Recursos e verbos | 18 endpoints em `controller/*` (GET, POST, PUT, PATCH, DELETE) |
| Status corretos | 201 + `Location` na criação, 204 sem corpo no DELETE, 404, 409 |
| Sub-recursos e ações | `/pedidos/{id}/itens`, `/pagamento`, `/cancelamento`, `/clientes/{id}/pedidos` |
| Filtros por query string | `?nome=`, `?situacao=`, `?clienteId=` |
| DTOs separados das entidades | `dto/request` (`toDomain`) e `dto/response` (`from`) |
| Erro padronizado | `ErroResponse` + `CampoInvalido` |
| Contrato documentado | `back-end/.../docs/DOCUMENTACAO_API_AULA15.md`, `GUIA_API_FRONTEND.md`, coleção Postman |

## Banco de dados e persistência

| Competência | Evidência |
|---|---|
| Mapeamento JPA | `@Entity`, `@MappedSuperclass`, `@Embeddable`, `@ManyToOne`, `@OneToMany(cascade, orphanRemoval)`, `@Enumerated(STRING)` |
| Spring Data JPA | query methods derivados (`findByNomeContainingIgnoreCaseAndAtivoTrue`, `findByCliente_Id`) |
| Desempenho de consulta | `@EntityGraph` para evitar N+1; `open-in-view=false` |
| SQL / DDL | `schema.sql` com PK identity, FK, `UNIQUE`, `CHECK`; `demo-data.sql` idempotente |
| Validação do esquema | `ddl-auto=validate` |
| PostgreSQL e H2 | PostgreSQL em execução; H2 em modo PostgreSQL nos testes |

## Validação e regras de negócio

| Competência | Evidência |
|---|---|
| Validação em camadas | Bean Validation nos DTOs → invariantes do domínio → constraints do banco |
| Regras de negócio | valor do pagamento = total; sem pagamento de pedido vazio; estoque nunca negativo |
| Exceções checked × unchecked | `ECommerceException` (checked, negócio) × `IllegalArgumentException` (dado inválido) |
| Tradução para HTTP | `GlobalExceptionHandler` |
| Regras por tipo de pagamento | chave Pix por tipo, código de barras de 44 dígitos, vencimento futuro, 1–12 parcelas |

## Testes

| Competência | Evidência |
|---|---|
| Testes unitários JUnit 5 | 36 testes de domínio, com `@BeforeEach`, `@DisplayName`, `assertThrows` |
| Mocks | Mockito (`mock`, `verifyNoInteractions`, `@Mock`), `@MockitoBean` |
| Teste de camada web | `@WebMvcTest` + MockMvc (`ApiControllerIT`, 8 testes) |
| Teste de persistência | `@DataJpaTest` + H2 (`RepositoryIT`, 3 testes) |
| Cobertura | JaCoCo integrado ao `mvn verify`; domínio entre 77% e 83% |
| Testes de front-end | Vitest: cliente HTTP, regras de pagamento, checkout (15 testes) |
| Planejamento | `docs/PLANO_DE_TESTES.md`, `docs/RELATORIO_COBERTURA_AULA11.md` |

## Arquitetura e organização de código

| Competência | Evidência |
|---|---|
| Arquitetura em camadas | controller → DTO → service → domínio → repository |
| Domínio independente do framework web | `model/*` não importa nada de Spring MVC |
| Front-end organizado | páginas por área, componentes reutilizáveis, único cliente HTTP |
| Containerização | `Dockerfile` multi-stage, usuário sem root |
| Infraestrutura declarativa | `render.yaml`, `vercel.json` |
| CI | `.github/workflows/ci.yml` com dois jobs (backend e frontend) e artefatos |

## Git e colaboração

| Competência | Evidência |
|---|---|
| Branches de feature | `feature/encapsulamento`, `feature/regras-negocio-pedido`, `feature/domain-error-handling`, `feature/aulas-10-14` |
| Pull requests | 14 merges no histórico |
| Rastreabilidade | commits referenciando issues `#30`–`#58` |
| Padrão de mensagens | Conventional Commits em 43 de 61 commits |
| Trabalho em dupla | divisão de papéis por aula registrada no README; revisão de PR pelo colega |

## Front-end (complementar)

React 19 com hooks e Context, React Router 7 com rotas aninhadas, formulários com erro por campo,
`localStorage`, design tokens em CSS e contraste verificado. Registrado no histórico com apoio de
assistente de IA (ver [CONTRIBUTIONS.md](CONTRIBUTIONS.md)).

---

## Estudado ou planejado, mas não implementado

Não listar como competência demonstrada **neste projeto**:

- Interface `ProcessadorPagamento` (citada no README da aula 08): o código usa `AutorizadorPagamento`.
- “Classe utilitária (Utils)” (roadmap, aula 03): não existe.
- Padrão DAO com JDBC (roadmap, aulas 12–13): a versão atual usa Spring Data JPA.
- Autenticação/autorização, gateway de pagamento real, persistência de pagamento.
- GitHub Wiki e GitHub Projects: decisão registrada no README; não verificável pelo repositório.
- Proteção da branch `main`: citada no README (aula 01); não verificável pelo repositório.
- Deploy em produção funcionando: configurado, mas não verificado nesta análise.
