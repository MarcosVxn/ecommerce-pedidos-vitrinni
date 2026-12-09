# Visão Técnica

![Arquitetura](MEDIA/diagrama-arquitetura.png)

## Estrutura do repositório

```text
ecommerce-pedidos-vitrinni/
├── back-end/ecommerce-pedidos-vitrinni/     Spring Boot (Maven)
│   ├── src/main/java/com/ecommerce/pedidos/vitrinni/
│   │   ├── controller/      3 REST controllers + GlobalExceptionHandler
│   │   ├── dto/request/     records de entrada (Bean Validation, toDomain)
│   │   ├── dto/response/    records de saída (from), ErroResponse
│   │   ├── service/         ProdutoService, ClienteService, PedidoService (+ 2 serviços em memória das aulas)
│   │   ├── model/           Client, Employee, Order, Payment, Product
│   │   ├── repository/      interfaces Spring Data JPA
│   │   └── exceptions/      hierarquia ECommerceException
│   ├── src/main/resources/  application*.properties, schema.sql, demo-data.sql
│   ├── src/test/java/       10 classes de teste
│   ├── docs/                API, guia do front-end, plano de testes, registros de aula, Postman
│   └── Dockerfile
├── frontend/                React + Vite
│   ├── src/pages/store/     Catalogo, Produto, Carrinho, Checkout, PedidoLoja
│   ├── src/pages/admin/     Pedidos, Produtos, Clientes
│   ├── src/components/      layouts, formulários, PedidoView, ui
│   ├── src/api.js           cliente HTTP único
│   ├── src/regras.js        regras de formulário espelhadas do domínio
│   └── src/*.test.js        Vitest
├── .github/workflows/ci.yml
├── render.yaml · DEPLOY.md
└── DiagramaDominio.pdf/.png  diagrama feito pela equipe
```

Tamanho aproximado: ~4,9 mil linhas em `back-end/.../src` e ~2,2 mil em `frontend/src`.

## Back-end

### Camadas

| Camada | Responsabilidade | Exemplo |
|---|---|---|
| Controller | HTTP: rotas, status, `Location`, conversão DTO ↔ domínio | `PedidoController.adicionarItem` → 201 |
| DTO | Contrato da API; `@Valid` barra entrada malformada | `PagamentoRequest.toDomain()` escolhe Pix/Boleto/Cartão com `switch` |
| Service | Caso de uso + transação | `PedidoService.adicionarItem` busca produto ativo, chama `pedido.addItem`, salva |
| Domínio | Regras e invariantes | `Pedido.realizarPagamento` |
| Repository | Consultas | `findByIdAndAtivoTrue`, `@EntityGraph(attributePaths = {"itens","itens.produto"})` |

Os services não repetem as regras: delegam ao domínio. O controller nunca recebe nem devolve entidade
JPA. Em `PedidoService`, os métodos de pagamento usam `@Transactional(rollbackFor = Exception.class)`,
porque as exceções do domínio são checked e o Spring, por padrão, não faz rollback nelas.

### Persistência

- PostgreSQL em execução; `schema.sql` cria as tabelas (`spring.sql.init.mode=always`) e o Hibernate só
  **valida** o mapeamento (`ddl-auto=validate`).
- O banco repete as regras: `CHECK (preco > 0)`, `CHECK (quantidade_estoque >= 0)`,
  `CHECK (situacao IN ('ABERTO','PAGO','CANCELADO'))`, `UNIQUE` em código, documento, e-mail e número do
  pedido, FKs com `RESTRICT`/`CASCADE`.
- `open-in-view=false`: o carregamento tardio não vaza para a camada web; listagens usam `@EntityGraph`.
- Configuração por variáveis de ambiente (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`,
  `PORT`), com valores padrão para desenvolvimento local.
- Perfil `demo` carrega `demo-data.sql` (idempotente via `ON CONFLICT`/`NOT EXISTS`); perfil `test` usa H2.

### Validação em três níveis

1. **Borda (DTO):** `@NotBlank`, `@Email`, `@Positive`, `@Min/@Max`, `@Pattern` → 400 com `campos`.
2. **Domínio:** construtores e setters → `IllegalArgumentException` (400) ou exceção de negócio (409).
3. **Banco:** constraints → `DataIntegrityViolationException` (409).

No frontend, `regras.js` repete as regras de pagamento só para apontar o campo certo; a API decide.

### Tratamento de erros

`GlobalExceptionHandler` (`@RestControllerAdvice`) mapeia exceções para status e um corpo único
(`ErroResponse`). Erros 500 registram a pilha no log e devolvem mensagem genérica. Ver
[API_OVERVIEW.md](API_OVERVIEW.md).

## Front-end

- **React 19 + React Router 7**, duas áreas com layouts próprios: loja (`/`) e painel (`/admin`).
- **Carrinho** em `localStorage` via Context (`cart.jsx`); o total no carrinho é estimativa, o oficial vem
  da API.
- **Checkout sem login:** escolhe ou cadastra cliente, cria pedido (`numero` = maior + 1, com nova tentativa
  em caso de 409), inclui um item por produto e leva à página do pedido para pagar ou cancelar.
- **`api.js`:** único ponto de `fetch`; `ApiError` com `status`, `titulo` e `campos`; trata 204, falha de
  rede e respostas não-JSON; mascara mensagens de banco.
- **Acessibilidade:** link “pular para o conteúdo”, rótulos em todos os campos, `aria-live` nos avisos,
  contraste das cores calculado em `frontend/docs/DESIGN.md` (todos ≥ 4,5:1).

## Testes

| Suíte | Classe | Testes | Tipo |
|---|---|---:|---|
| Domínio | `ProdutoTest` | 7 | unitário |
| | `ClienteTest`, `FuncionarioTest` | 4 + 3 | unitário |
| | `ItemPedidoTest`, `PedidoTest` | 4 + 12 | unitário (Mockito para o autorizador) |
| | `FormaPagamentoTest` | 6 | unitário |
| Serviços | `ServiceUnitTest` | 4 | unitário com repositórios mockados |
| | `ServiceIT` | 2 | serviços em memória (catálogo e clientes das aulas) |
| Persistência | `RepositoryIT` | 3 | `@DataJpaTest` com H2 |
| HTTP | `ApiControllerIT` | 8 | MockMvc com services mockados: status, `Location`, corpo de erro |
| **Backend** | | **53** | último relatório Surefire: 53 executados, 0 falhas |
| Front-end | `api.test.js`, `regras.test.js`, `checkout.test.js` | 7 + 6 + 2 = **15** | Vitest — executado nesta análise: 15/15 |

**Cobertura (JaCoCo, relatório de 02/12/2026):** 44% das instruções no total; nos pacotes de domínio,
`Product` 83%, `Order` 80%, `Client` 77%. O pacote `Payment` aparece com 20% porque contém `App.java`, um
`main` demonstrativo das aulas (o plano de testes o exclui do escopo).

O backend não foi recompilado nesta análise: `mvn` reescreveria arquivos de `target/`, que estão
versionados no Git.

## CI/CD e deploy

- **GitHub Actions** (`ci.yml`) em push/PR para `main`: Java 25 + `mvn -B verify`, publica o relatório
  JaCoCo e o JAR; Node 22 + `npm ci && npm test && npm run build`.
- **Docker:** build multi-stage (Maven → JRE 25), usuário sem privilégios, heap limitada a 70% da memória.
- **Render** (`render.yaml`): serviço web Docker + PostgreSQL gerenciado, health check em `/produtos`,
  perfil `demo`.
- **Vercel** (`vercel.json`): SPA com rewrite de `/api/*` para o backend.
- Estado do deploy: configurado no repositório. Em 09/12/2026 o endereço do Render não respondeu em 60 s
  (plano gratuito hiberna), então o ambiente publicado não foi verificado.

## Como rodar localmente

```powershell
# backend (PostgreSQL local em localhost:5432, banco "vitrinni")
cd back-end/ecommerce-pedidos-vitrinni
mvn spring-boot:run            # http://localhost:8080

# frontend
cd frontend
npm install
npm run dev                    # http://localhost:5173  e  /admin
```

## Limitações e pendências

| Tema | Situação |
|---|---|
| Pagamento | Autorizador sempre aprova (`pagamento -> true`, marcado como `shortcut` no código); forma de pagamento não é persistida |
| Segurança | Sem autenticação nem autorização; painel aberto |
| Concorrência | Baixa de estoque sem `@Version`/lock |
| Erros | Rota inexistente responde 500; 409 de integridade expõe SQL |
| Modelo | `data` como `int` AAAAMMDD; `numero` definido pelo cliente da API |
| Superfície não exposta | `removeItem`, `ProdutoService.reativar`, listagem de inativos, `Funcionario` |
| Código legado das aulas | `App.java`, `CustomerService`, `ProductCatalog` (em memória); `ItemPedidoRepository` e `SituacaoPagamento` sem uso |
| Repositório | `target/` e `.idea/` versionados; README raiz desatualizado (checklist vazia, estrutura de pastas genérica) |
| Migrações | `schema.sql` com `IF NOT EXISTS` em vez de ferramenta de migração |

## Sugestões de evolução

1. **Persistir o pagamento** (entidade `Pagamento` com `SituacaoPagamento`, herança `SINGLE_TABLE`) e
   integrar um gateway real atrás de `AutorizadorPagamento`.
2. **Spring Security** com JWT: cliente autenticado na loja, papéis (`Cargo`) no painel — o que daria uso
   a `Funcionario`.
3. **`@Version` em `Produto`** (lock otimista) e teste de concorrência para a baixa de estoque.
4. **Corrigir o handler:** 404/405 para rota/método, mensagem própria para violação de integridade.
5. **Flyway** no lugar de `schema.sql`; `LocalDate` para a data; número do pedido gerado pelo servidor.
6. **OpenAPI/Swagger** gerado a partir dos controllers.
7. **Testcontainers** com PostgreSQL real nos testes de repositório.
8. Remover `target/` e `.idea/` do Git, mover `App`/serviços em memória para um módulo de exemplos e
   atualizar o README raiz.
9. Expor `removeItem`, reativação e listagem de produtos inativos.
