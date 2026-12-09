# API REST — Visão geral

Base local: `http://localhost:8080` (no navegador, via `/api`). JSON em todas as rotas. Sem autenticação.
Fonte: `controller/*`, `dto/*`, `GlobalExceptionHandler`. A documentação completa da equipe está em
`back-end/ecommerce-pedidos-vitrinni/docs/` (inclui coleção Postman).

## Endpoints (18)

### Produtos — `ProdutoController`

| Método | Rota | Resposta | Observação |
|---|---|---|---|
| GET | `/produtos?nome=` | 200 `ProdutoResponse[]` | Só ativos; `nome` filtra por trecho, sem diferenciar maiúsculas |
| GET | `/produtos/{id}` | 200 · 404 | Inativo responde 404 |
| POST | `/produtos` | 201 + `Location` | Bean Validation + invariantes do domínio |
| PUT | `/produtos/{id}` | 200 · 404 | Substitui tudo (omitir `imagemUrl` remove a imagem) |
| DELETE | `/produtos/{id}` | 204 | **Inativação lógica** (`ativo = false`) |

### Clientes — `ClienteController`

| Método | Rota | Resposta | Observação |
|---|---|---|---|
| GET | `/clientes` | 200 | |
| GET | `/clientes/{id}` | 200 · 404 | |
| POST | `/clientes` | 201 + `Location` | Endereço aninhado obrigatório |
| PUT | `/clientes/{id}` | 200 · 404 | |
| PATCH | `/clientes/{id}` | 200 | Só `{ "email" }` |
| DELETE | `/clientes/{id}` | 204 · 409 | Cliente com pedidos → 409 (FK `RESTRICT`) |

### Pedidos — `PedidoController`

| Método | Rota | Resposta | Observação |
|---|---|---|---|
| GET | `/pedidos?clienteId=&situacao=` | 200 | Um filtro por vez (`clienteId` tem precedência) |
| GET | `/pedidos/{id}` | 200 · 404 | Itens e total calculado |
| GET | `/clientes/{clienteId}/pedidos` | 200 | |
| POST | `/pedidos` | 201 · 404 | `{ numero, clienteId, data }` |
| POST | `/pedidos/{id}/itens` | 201 · 404 · 409 | Baixa o estoque |
| POST | `/pedidos/{id}/pagamento` | 200 · 400 · 409 | Valor deve ser igual ao total |
| POST | `/pedidos/{id}/cancelamento` | 200 · 409 | Repõe o estoque |

## Contrato de erro

Todas as falhas devolvem `ErroResponse` (`status`, `erro`, `mensagem`, `caminho`, `instante` e, só para
Bean Validation, `campos[]`).

| Origem | HTTP |
|---|---|
| `MethodArgumentNotValidException` (Bean Validation) | 400 com `campos` |
| `IllegalArgumentException`, JSON ilegível, parâmetro inválido | 400 |
| `*NaoEncontrado*` | 404 |
| `EstoqueInsuficiente`, `PedidoInvalido`, `PagamentoRecusado`, `DataIntegrityViolation` | 409 |
| `DataAccessException`, demais | 500 com mensagem genérica (detalhe só no log) |

## Exemplos reais

> **Origem:** requisições e respostas **capturadas** em 09/12/2026, com o JAR do projeto rodando
> localmente (H2 em memória, modo PostgreSQL). Dados fictícios. Só o campo `instante` muda entre execuções.

### Criar produto — `201 Created`

```http
POST /produtos
Content-Type: application/json

{
  "codigo": "VT-101",
  "nome": "Fone de ouvido over-ear",
  "descricao": "Conchas acolchoadas e arco ajustável, para ouvir por horas sem cansar.",
  "preco": 349.9,
  "quantidadeEmEstoque": 15,
  "imagemUrl": "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800&q=75&auto=format&fit=crop"
}
```

```json
{
  "id": 1,
  "codigo": "VT-101",
  "nome": "Fone de ouvido over-ear",
  "descricao": "Conchas acolchoadas e arco ajustável, para ouvir por horas sem cansar.",
  "preco": 349.9,
  "estoque": 15,
  "ativo": true,
  "imagemUrl": "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800&q=75&auto=format&fit=crop"
}
```

### Criar cliente — `201 Created`

```http
POST /clientes

{
  "nome": "Ana Souza",
  "documento": "12345678909",
  "email": "ana@exemplo.com",
  "telefone": "11987654321",
  "endereco": {
    "logradouro": "Rua das Flores", "numero": "120", "bairro": "Centro",
    "cidade": "São Paulo", "estado": "SP", "cep": "01001-000"
  }
}
```

A resposta repete os dados com `"id": 1`.

### Criar pedido e incluir item

```http
POST /pedidos
{ "numero": 1001, "clienteId": 1, "data": 20261201 }
```

```json
{ "id": 1, "numero": 1001, "clienteId": 1, "data": 20261201, "situacao": "ABERTO", "total": 0, "itens": [] }
```

```http
POST /pedidos/1/itens
{ "produtoId": 1, "quantidade": 1 }
```

```json
{
  "id": 1, "numero": 1001, "clienteId": 1, "data": 20261201, "situacao": "ABERTO", "total": 349.9,
  "itens": [ { "id": 1, "produtoId": 1, "quantidade": 1, "preco": 349.9, "total": 349.9 } ]
}
```

### Pagar com Pix — `200 OK`

Depois de incluir também 2 canecas (R$ 59,90 cada):

```http
POST /pedidos/1/pagamento
{
  "tipo": "PIX",
  "valor": 469.7,
  "dataDoPagamento": "2026-12-09",
  "tipoChavePix": "EMAIL",
  "chavePix": "ana@exemplo.com"
}
```

```json
{
  "id": 1, "numero": 1001, "clienteId": 1, "data": 20261201, "situacao": "PAGO", "total": 469.7,
  "itens": [
    { "id": 1, "produtoId": 1, "quantidade": 1, "preco": 349.9, "total": 349.9 },
    { "id": 2, "produtoId": 2, "quantidade": 2, "preco": 59.9, "total": 119.8 }
  ]
}
```

Para boleto: `"tipo": "BOLETO"`, `codigoDeBarras` (44 dígitos) e `dataDeVencimento`. Para cartão:
`"tipo": "CARTAO"`, `numeroCartao` (16 dígitos), `bandeira` e `parcelas` (1–12). A resposta não devolve
dados do pagamento (ele não é persistido).

### Erros

**400 — Bean Validation** (`POST /produtos` com `codigo` vazio e `preco` negativo):

```json
{
  "status": 400, "erro": "Dados inválidos", "mensagem": "Há campos inválidos na requisição",
  "caminho": "/produtos", "instante": "2026-12-09T13:27:36.610729500Z",
  "campos": [
    { "campo": "preco", "mensagem": "must be greater than 0" },
    { "campo": "codigo", "mensagem": "must not be blank" }
  ]
}
```

**400 — regra de domínio** (pagamento com valor diferente do total):

```json
{
  "status": 400, "erro": "Requisição inválida",
  "mensagem": "Valor do pagamento divergente. Esperado: R$ 354.90, informado: R$ 1",
  "caminho": "/pedidos/2/pagamento", "instante": "2026-12-09T13:27:36.650836800Z"
}
```

**404** (`GET /produtos/9999`):

```json
{ "status": 404, "erro": "Não encontrado", "mensagem": "Produto não encontrado. Codigo: 9999",
  "caminho": "/produtos/9999", "instante": "2026-12-09T13:27:36.622772800Z" }
```

**409 — estoque** (incluir produto com estoque 0):

```json
{ "status": 409, "erro": "Conflito",
  "mensagem": "Estoque insuficiente para Sérum facial 30 ml. Disponível: 0, solicitado: 1",
  "caminho": "/pedidos/2/itens", "instante": "2026-12-09T13:27:36.634802700Z" }
```

**409 — estado do pedido** (cancelar pedido pago):

```json
{ "status": 409, "erro": "Conflito", "mensagem": "Operação não permitida. O pedido está PAGO",
  "caminho": "/pedidos/1/cancelamento", "instante": "2026-12-09T13:27:36.642314800Z" }
```

## Comportamentos a corrigir (observados na mesma execução)

- **409 de integridade expõe SQL.** Código de produto duplicado devolve em `mensagem` o texto do banco
  (comando e nome da constraint). O frontend troca por uma mensagem genérica (`mensagemSegura` em
  `src/api.js`); a correção definitiva é no `GlobalExceptionHandler`.
- **Rota ou método inexistente → 500**, porque o handler genérico captura `NoResourceFoundException` e
  `HttpRequestMethodNotSupportedException`; o esperado seria 404/405.
- **`ProdutoNaoEncontrado` diz “Codigo”** mesmo quando o valor é o ID.
- **Mensagens de Bean Validation** seguem o idioma do cliente (`Accept-Language`): em inglês via `curl`,
  em português no navegador.
- **Não há CORS**, por decisão: o frontend usa proxy na mesma origem.
