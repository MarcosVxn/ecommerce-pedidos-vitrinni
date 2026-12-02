# Telas, fluxos e endpoints

O contrato completo (DTOs, exemplos, códigos de erro) está em
[`GUIA_API_FRONTEND.md`](../../back-end/ecommerce-pedidos-vitrinni/docs/GUIA_API_FRONTEND.md). Este arquivo
registra só o que o front-end usa e o que foi conferido no código do backend (Controllers, DTOs,
`GlobalExceptionHandler`, serviços e domínio).

Todas as chamadas passam por `src/api.js` com o prefixo `VITE_API_BASE_URL` (`/api`).

## Loja

| Tela | Chamada | Observações |
|---|---|---|
| Catálogo `/` | `GET /produtos?nome=` | Busca feita no servidor. A API só retorna produtos **ativos**. |
| Produto `/produto/:id` | `GET /produtos/{id}` | Produto inativo responde 404 → mensagem da API. |
| Carrinho `/carrinho` | — | Só no navegador (`localStorage`). Quantidade limitada ao estoque visto no catálogo; o total é uma **estimativa**. |
| Checkout `/checkout` | `GET /clientes` · `POST /clientes` | Sem login: escolhe um cliente cadastrado ou cadastra um novo (erros por campo vêm de `campos`). |
| | `GET /pedidos` → `POST /pedidos` | `numero` = maior número existente + 1; se a API responder 409, recalcula e tenta mais uma vez. `data` = hoje em `AAAAMMDD`. |
| | `POST /pedidos/{id}/itens` (um por produto) | Cada inclusão **reserva estoque**. Se um item falhar (ex.: 409 estoque insuficiente), os outros continuam; o pedido abre com o aviso e os itens recusados ficam no carrinho. |
| Pedido `/pedido/:id` | `GET /pedidos/{id}`, `GET /clientes/{id}`, `GET /produtos` | Itens, total e situação vêm sempre da API. Nome do produto vem da lista de ativos; item de produto inativado aparece como “Produto #id”. |
| | `POST /pedidos/{id}/pagamento` | Só em `ABERTO`. `valor` = `total` da última resposta (a API exige igualdade exata). Aviso de demonstração. |
| | `POST /pedidos/{id}/cancelamento` | Só em `ABERTO`, com confirmação. A API devolve o estoque. |

## Painel

| Tela | Chamada | Observações |
|---|---|---|
| Produtos | `GET /produtos?nome=` | Apenas ativos. Não há listagem nem reativação de inativos na API. |
| | `POST /produtos` · `PUT /produtos/{id}` | `preco` > 0, estoque ≥ 0, `imagemUrl` opcional (http/https); erros por campo. O PUT sempre envia `imagemUrl` (vazio → `null` remove). |
| | `DELETE /produtos/{id}` → 204 | Inativa (some da lista); confirmação explica isso. |
| Clientes | `GET /clientes` · `POST` · `PUT /clientes/{id}` | Todos os campos obrigatórios, endereço aninhado (`endereco.cep` etc.). |
| | `PATCH /clientes/{id}` `{ "email" }` | Formulário separado “Alterar somente o e-mail”. |
| | `DELETE /clientes/{id}` → 204 | Cliente com pedidos → 409 (mensagem amigável, ver abaixo). |
| Pedidos | `GET /pedidos`, `?situacao=`, `?clienteId=` | **Um filtro por vez**: a API ignora `situacao` quando recebe `clienteId`. |
| | `POST /pedidos` | Cliente, número sugerido (editável) e data. Leva ao detalhe para incluir itens. |
| Detalhe do pedido | mesmas chamadas da página de pedido da loja + `POST /pedidos/{id}/itens` | Inclusão de itens só no painel e só em `ABERTO`. |

## Pagamento (`PagamentoRequest`)

Sempre: `tipo`, `valor`, `dataDoPagamento` (hoje, `yyyy-MM-dd`). Por tipo:

| Tipo | Campos | Validação repetida no front |
|---|---|---|
| `PIX` | `tipoChavePix` (`CPF`, `CNPJ`, `EMAIL`, `TELEFONE`), `chavePix` | CPF 11 dígitos, TELEFONE 10–11, EMAIL com `@`. CNPJ: o front exige 14 dígitos (o backend não valida). Pontuação é removida antes do envio. |
| `BOLETO` | `codigoDeBarras`, `dataDeVencimento` | 44 dígitos; vencimento a partir de hoje. |
| `CARTAO` | `numeroCartao`, `bandeira`, `parcelas` | 16 dígitos; bandeira obrigatória; 1–12 parcelas. |

O backend devolve essas regras como **400 sem `campos`**; por isso `src/regras.js` as repete para apontar o
campo. A decisão final continua sendo da API. O autorizador aprova sempre e o pagamento não é persistido
nem retornado: a única evidência é a situação `PAGO`.

## Erros

`ApiError` (em `src/api.js`) expõe `status`, `titulo` (`erro`), `message` (`mensagem`) e `campos`
(`{ "endereco.cep": "..." }`).

- 400 de validação → alerta + campos destacados (`is-invalid` / `invalid-feedback`).
- 400 de domínio/JSON, 404, 409 → alerta com `erro` e `mensagem`.
- Falha de rede ou 5xx sem corpo JSON (ex.: proxy sem backend) → “Não foi possível conectar à API…”.
- `204` não é lido como JSON.

## Divergências entre o GUIA e o código atual

1. **Variáveis do banco:** o GUIA cita `DB_URL`/`DB_USER`/`DB_PASSWORD`, mas `application.properties` fixa
   URL, usuário e senha; essas variáveis não têm efeito.
2. **`VITE_API_BASE_URL=http://localhost:8080`** (sugerido no GUIA) só funciona com CORS, que o backend não
   tem. O front usa `/api` + proxy do Vite.
3. **Valor de pagamento diferente do total** retorna **400**, não 409.
4. **Erros de domínio** (pagamento, formato de e-mail no PATCH) vêm **sem `campos`**.
5. **Regras não descritas no GUIA:** incluir item baixa estoque; cancelar devolve; só pedidos `ABERTO` mudam;
   pedido sem itens não pode ser pago (409); `data` é um inteiro sem validação; filtros de `/pedidos` não se
   combinam; `POST /itens` responde 201 sem `Location`; `GET /produtos` só traz ativos.
6. **409 de integridade expõe SQL:** em duplicidade ou exclusão de cliente com pedidos, `mensagem` traz o
   texto cru do banco (comando e nome de constraint), ao contrário do que o GUIA afirma. O front troca essa
   mensagem por uma genérica (`mensagemSegura` em `src/api.js`); a correção definitiva é no
   `GlobalExceptionHandler`.
7. **Rota inexistente / método errado** caem no handler genérico e retornam 500 em vez de 404/405.
8. **`Location`** volta como URL absoluta do backend (`http://localhost:8080/produtos/2`), fora do proxy. O
   front não o usa: o corpo do 201 já traz o recurso com `id`.

## Limitações conhecidas

- Sem autenticação: qualquer pessoa com o link acessa o painel e qualquer pedido por `id`.
- Sem paginação/ordenação na API: as listas mostram tudo o que a API devolve, na ordem dela.
- Imagem de produto: `imagemUrl` opcional (só URL http/https, sem upload). Sem URL, ou se ela não carregar, o
  card mostra o monograma local (ver `DESIGN.md`). O formulário do painel tem prévia e “Remover imagem”.
