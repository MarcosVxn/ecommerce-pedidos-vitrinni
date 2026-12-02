# Decisões visuais

**Fonte de verdade pendente:** o arquivo do Figma (logo Vitrinni, “Home — Desktop”, telas de produtos e
pedidos) não pôde ser lido — a integração Figma MCP atingiu o limite do plano Starter (de novo em 02/12/2026). A
interface foi construída com a paleta definida pelo Marcos e padrões do Bootstrap; quando os exports
estiverem em `frontend/design-ref/`, a comparação visual e os ajustes de layout ficam pendentes.

## Tokens (`src/theme.css`)

| Token | Valor | Uso |
|---|---|---|
| `--vt-cream` | `#F7E4CB` | Fundo da aplicação |
| `--vt-paper` | `#FFF8EF` | Superfícies: cards, tabelas, formulários |
| `--vt-blue` | `#B9CDDD` | Apoio: menu do painel, botão secundário |
| `--vt-blue-soft` | `#E3EBF2` | Cabeçalho de tabelas, notas |
| `--vt-ink` | `#4C4048` | Texto e ênfase |
| `--vt-ink-muted` | `#6B5D66` | Texto secundário |
| `--vt-violet` | `#473598` | Acento de marca: botões primários, links, foco — amostrado do logo oficial (hover `#3A2B7D`) |
| `--vt-line` | `#E2CFB6` | Bordas |

Situação do pedido: Aberto (âmbar), Pago (verde), Cancelado (vermelho), sempre com rótulo em texto.

### Contraste (WCAG 2.x, calculado)

| Texto / fundo | Razão |
|---|---|
| ink / creme | 7.93 |
| ink / papel | 9.34 |
| ink / azul | 6.02 |
| ink-muted / creme | 5.00 |
| branco / violeta (botão) | 9.41 |
| violeta / creme (link) | 7.58 |
| violeta / papel (item ativo do menu) | 8.93 |
| violeta / azul claro | 7.81 |
| rótulos de situação | ≥ 6.58 |

Todos acima de 4.5:1 (AA para texto normal).

## Tipografia e espaçamento

- Pilha de sistema (`system-ui`, Segoe UI, Roboto…), escala do Bootstrap.
- **Lenia Sans não foi aplicada.** O ZIP recebido é a versão DEMO (só Regular, licença “personal use only”) e
  todos os caracteres acentuados (á, ã, ç, é, ó…) apontam para um glifo de marca d'água — “Catálogo” saía com um
  bloco no lugar do “á”. Limitar a fonte ao ASCII misturava duas fontes na mesma palavra. Para usar: comprar a
  licença (o aviso do ZIP traz o link), colocar o `.ttf` completo em `public/fonts/` (pasta no `.gitignore`;
  nunca versionar a demo) e declarar `@font-face` só com os pesos que o arquivo tiver.
- Espaçamento do Bootstrap (`p-3`/`p-md-4`, `g-4`); superfícies com raio de 0,75rem e borda de 1px.
- Valores monetários com algarismos tabulares e alinhados à direita nas tabelas.

## Componentes

- **Loja × painel:** a loja tem cabeçalho claro e conteúdo centralizado; o painel tem menu lateral azul que vira
  barra horizontal abaixo de 768px.
- **Imagem de produto (`ProductArt` em `src/pages/store/Catalogo.jsx`):** carrega `imagemUrl` com
  `loading="lazy"` num quadro 4:3 que reserva o espaço (sem salto de layout) e `object-fit: cover`. Sem URL,
  ou se ela falhar (`onError`), mostra o monograma local (inicial + código) sobre o azul da paleta — não finge
  ser foto. No card a imagem é decorativa (`alt=""`, o nome vem logo abaixo); no detalhe, `alt` = nome e o
  fallback anuncia “{nome} — sem foto”. No painel: miniatura 48px na tabela e prévia no formulário.
- **Tabelas do painel:** cabeçalho em caixa-alta pequena sobre azul claro; rolagem horizontal no celular.
- **Formulários:** label sempre visível, erro por campo ligado via `aria-describedby`, `noValidate` (a validação é
  da API, exceto as regras de pagamento repetidas no front).
- **Confirmações:** `<dialog>` nativo (foco preso, Esc fecha) só para ações destrutivas (inativar, excluir,
  cancelar).
- **Logo:** oficial em `public/assets/branding/logo-vitrinni.png` (componente `Brand` em
  `src/components/Layouts.jsx`, 56px). O PNG recebido tem só 88×88: o nome dentro dele fica pequeno, e falta um
  export maior ou SVG. O favicon é o próprio logo (`public/favicon.png`, 88×88).
- Ícones: Bootstrap Icons.
