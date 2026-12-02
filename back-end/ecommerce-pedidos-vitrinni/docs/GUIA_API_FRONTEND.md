# Guia da API Vitrinni para React + Bootstrap

Contrato conferido nos Controllers, DTOs e `GlobalExceptionHandler` atuais.

## Execução

O backend usa `http://localhost:8080` por padrão e exige PostgreSQL configurado:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/vitrinni"
$env:DB_USER="vitrinni"
$env:DB_PASSWORD="sua_senha"
mvn spring-boot:run
```

No frontend Vite:

```env
VITE_API_BASE_URL=http://localhost:8080
```

Não há autenticação, JWT, CORS configurado, paginação ou ordenação exposta.

## Contrato HTTP

| Método | Caminho | Body | Sucesso |
|---|---|---|---|
| GET | `/produtos` | —; query opcional `nome` | 200 |
| GET | `/produtos/{id}` | — | 200 |
| POST | `/produtos` | `ProdutoRequest` | 201 + `Location` |
| PUT | `/produtos/{id}` | `ProdutoRequest` | 200 |
| DELETE | `/produtos/{id}` | — | 204 |
| GET | `/clientes` | — | 200 |
| GET | `/clientes/{id}` | — | 200 |
| POST | `/clientes` | `ClienteRequest` | 201 + `Location` |
| PUT | `/clientes/{id}` | `ClienteRequest` | 200 |
| PATCH | `/clientes/{id}` | `ClientePatchRequest` | 200 |
| DELETE | `/clientes/{id}` | — | 204 |
| GET | `/pedidos` | —; query opcional `clienteId`, `situacao` | 200 |
| GET | `/pedidos/{id}` | — | 200 |
| GET | `/clientes/{clienteId}/pedidos` | — | 200 |
| POST | `/pedidos` | `PedidoRequest` | 201 + `Location` |
| POST | `/pedidos/{id}/itens` | `ItemPedidoRequest` | 201 |
| POST | `/pedidos/{id}/pagamento` | `PagamentoRequest` | 200 |
| POST | `/pedidos/{id}/cancelamento` | — | 200 |

## DTOs e exemplos

### Produtos

`ProdutoRequest`:

```json
{
  "codigo": "P1",
  "nome": "Notebook",
  "descricao": "Notebook para estudos",
  "preco": 3500.00,
  "quantidadeEmEstoque": 10,
  "imagemUrl": "https://cdn.exemplo.com/produtos/p1.jpg"
}
```

`codigo` e `nome` são obrigatórios; `preco` deve ser positivo; estoque pode ser
zero. `imagemUrl` é opcional: URL `http`/`https` de uma imagem já publicada (até
1000 caracteres; a API guarda só o endereço, não há upload). Ausente, `null` ou
`""` = produto sem imagem; outro esquema (`ftp:`, `javascript:`, texto solto)
devolve 400 com `campos[].campo = "imagemUrl"`. Como o PUT substitui o produto
inteiro, um PUT sem `imagemUrl` **remove** a imagem (igual a `descricao`): reenvie
o valor atual para mantê-la. `ProdutoResponse`:

```json
{
  "id": 1,
  "codigo": "P1",
  "nome": "Notebook",
  "descricao": "Notebook para estudos",
  "preco": 3500.00,
  "estoque": 10,
  "ativo": true,
  "imagemUrl": "https://cdn.exemplo.com/produtos/p1.jpg"
}
```

Produtos antigos voltam com `"imagemUrl": null`. No banco, a coluna `produto.imagem_url`
(`VARCHAR(1000)`, nula) é criada pelo `schema.sql` com `ADD COLUMN IF NOT EXISTS`, sem
apagar dados.

DELETE inativa o produto; não apaga histórico de pedidos.

### Clientes

`ClienteRequest`:

```json
{
  "nome": "Ana",
  "documento": "12345678900",
  "email": "ana@example.com",
  "telefone": "11999999999",
  "endereco": {
    "logradouro": "Rua A",
    "numero": "10",
    "bairro": "Centro",
    "cidade": "São Paulo",
    "estado": "SP",
    "cep": "01000-000"
  }
}
```

Todos os campos são obrigatórios; e-mail precisa ser válido. A resposta possui
os mesmos campos e também `id`. PATCH aceita apenas:

```json
{ "email": "novo@example.com" }
```

### Pedidos

Criar pedido:

```json
{ "numero": 1001, "clienteId": 1, "data": 20261201 }
```

Adicionar item:

```json
{ "produtoId": 1, "quantidade": 2 }
```

Resposta de pedido:

```json
{
  "id": 1,
  "numero": 1001,
  "clienteId": 1,
  "data": 20261201,
  "situacao": "ABERTO",
  "total": 7000.00,
  "itens": [
    { "id": 1, "produtoId": 1, "quantidade": 2, "preco": 3500.00, "total": 7000.00 }
  ]
}
```

`situacao` pode ser `ABERTO`, `PAGO` ou `CANCELADO`. O frontend não deve alterar
esse campo diretamente.

Pagamento PIX:

```json
{
  "tipo": "PIX",
  "valor": 7000.00,
  "dataDoPagamento": "2026-12-01",
  "chavePix": "ana@example.com",
  "tipoChavePix": "EMAIL"
}
```

Também existem `BOLETO` e `CARTAO`. Para boleto, use `codigoDeBarras` e
`dataDeVencimento`; para cartão, use `numeroCartao`, `bandeira` (`VISA`,
`MASTERCARD`, `ELO`, `AMERICAN_EXPRESS`) e `parcelas` de 1 a 12.

O autorizador atual é didático e aprova automaticamente; não é gateway real.

## Erros

```json
{
  "status": 400,
  "erro": "Dados inválidos",
  "mensagem": "Há campos inválidos na requisição",
  "caminho": "/produtos",
  "instante": "2026-11-27T22:00:00Z",
  "campos": [
    { "campo": "preco", "mensagem": "deve ser maior que 0" }
  ]
}
```

`campos` só aparece em erros de Bean Validation.

| Status | Situação |
|---:|---|
| 400 | JSON inválido, parâmetro inválido ou validação |
| 404 | Produto, cliente ou pedido inexistente |
| 409 | Estoque insuficiente, pagamento recusado, estado inválido, duplicidade ou integridade |
| 500 | Falha inesperada; resposta não expõe SQL ou stack trace |

Não existem respostas 401/403 porque autenticação/autorização não foram implementadas.

## Fluxo React

Centralize as requisições:

```javascript
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

export async function request(path, options = {}) {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers: {
      ...(options.body ? { "Content-Type": "application/json" } : {}),
      ...options.headers,
    },
  });

  if (response.status === 204) return null;
  const body = await response.json();
  if (!response.ok) {
    const error = new Error(body.mensagem || `HTTP ${response.status}`);
    error.status = response.status;
    error.body = body;
    throw error;
  }
  return body;
}
```

Exemplo de criação, preservando `Location`:

```javascript
const response = await fetch(`${API_BASE_URL}/produtos`, {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify(produtoRequest),
});
const location = response.headers.get("Location");
const produto = await response.json();
```

Use Bootstrap para estados `loading`, `alert alert-danger`, `is-invalid` e
`invalid-feedback`. O backend continua sendo a fonte da verdade para estoque,
totais e transições do pedido.
