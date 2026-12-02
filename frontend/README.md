# Vitrinni — Front-end

Loja e painel administrativo em **React + Vite + Bootstrap 5** (JavaScript), integrados à API Spring Boot em
[`back-end/ecommerce-pedidos-vitrinni`](../back-end/ecommerce-pedidos-vitrinni).

- Loja: `/` (catálogo), `/produto/:id`, `/carrinho`, `/checkout`, `/pedido/:id`
- Painel: `/admin/pedidos`, `/admin/produtos`, `/admin/clientes`

Mapa de telas e endpoints: [docs/TELAS_E_ENDPOINTS.md](docs/TELAS_E_ENDPOINTS.md) · Decisões visuais: [docs/DESIGN.md](docs/DESIGN.md)

## Requisitos

- Node.js 20.19+ ou 22.12+ (exigência do Vite 8)
- Backend rodando em `http://localhost:8080` (veja a seção abaixo)

## Executar

```powershell
cd frontend
npm install
copy .env.example .env   # opcional: os valores padrão já funcionam
npm run dev              # http://localhost:5173
```

| Comando | O que faz |
|---|---|
| `npm run dev` | Servidor de desenvolvimento com proxy para a API |
| `npm run build` | Gera `dist/` |
| `npm run preview` | Serve `dist/` com o mesmo proxy |
| `npm test` | Testes unitários (Vitest) do cliente HTTP e das regras de pagamento |

## Configuração

| Variável | Padrão | Uso |
|---|---|---|
| `VITE_API_BASE_URL` | `/api` | Prefixo que o navegador usa para chamar a API |
| `VITE_PROXY_TARGET` | `http://localhost:8080` | Para onde o Vite (`dev`/`preview`) encaminha `/api/*` |

**Por que o proxy:** o backend não configura CORS. Uma chamada direta do navegador de `:5173` para `:8080`
é bloqueada, então o Vite recebe `/api/produtos` e repassa como `/produtos` para o Spring. Se um dia o
backend liberar CORS (ou se front e API forem servidos na mesma origem), basta apontar `VITE_API_BASE_URL`
para a URL da API.

## Subir o backend

Com PostgreSQL (configuração padrão do projeto, credenciais fixas em `application.properties`):

```powershell
cd back-end/ecommerce-pedidos-vitrinni
mvn spring-boot:run
```

Sem PostgreSQL disponível, dá para demonstrar com o banco em memória (H2) do perfil `test`, que já existe
no projeto. Os dados somem quando o processo para:

```powershell
mvn spring-boot:test-run "-Dspring-boot.run.arguments=--spring.profiles.active=test"
```

## Estrutura

```
src/
  api.js            cliente HTTP único (erros, 204, filtros) + funções por recurso
  regras.js         regras espelhadas do domínio (pagamento, número e data do pedido)
  cart.jsx          carrinho no navegador (localStorage)
  theme.css         tokens da paleta sobre o Bootstrap
  components/       layouts, formulários compartilhados e visão do pedido
  pages/store/      telas da loja
  pages/admin/      telas do painel
```
