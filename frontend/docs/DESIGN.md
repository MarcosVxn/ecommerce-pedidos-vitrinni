# Decisões visuais

**Fonte de verdade pendente:** o arquivo do Figma (logo Vitrinni, “Home — Desktop”, telas de produtos e
pedidos) não pôde ser lido nesta entrega — a integração Figma MCP atingiu o limite do plano Starter. A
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
| `--vt-violet` | `#5B3F8C` | Acento de marca: botões primários, links, foco — **provisório até amostrar o violeta do logo** |
| `--vt-line` | `#E2CFB6` | Bordas |

Situação do pedido: Aberto (âmbar), Pago (verde), Cancelado (vermelho), sempre com rótulo em texto.

### Contraste (WCAG 2.x, calculado)

| Texto / fundo | Razão |
|---|---|
| ink / creme | 7.93 |
| ink / papel | 9.34 |
| ink / azul | 6.02 |
| ink-muted / creme | 5.00 |
| branco / violeta (botão) | 8.29 |
| violeta / creme (link) | 6.67 |
| violeta / papel (item ativo do menu) | 7.86 |
| rótulos de situação | ≥ 6.58 |

Todos acima de 4.5:1 (AA para texto normal).

## Tipografia e espaçamento

- Pilha de sistema (`system-ui`, Segoe UI, Roboto…), escala do Bootstrap. Trocar pela fonte do Figma quando
  identificada.
- Espaçamento do Bootstrap (`p-3`/`p-md-4`, `g-4`); superfícies com raio de 0,75rem e borda de 1px.
- Valores monetários com algarismos tabulares e alinhados à direita nas tabelas.

## Componentes

- **Loja × painel:** a loja tem cabeçalho claro e conteúdo centralizado; o painel tem menu lateral azul que vira
  barra horizontal abaixo de 768px.
- **Card de produto:** a API não tem imagens. O card usa um monograma (inicial do nome + código) sobre o
  gradiente azul da paleta — não é foto e não finge ser. Substituir quando houver imagens reais.
- **Tabelas do painel:** cabeçalho em caixa-alta pequena sobre azul claro; rolagem horizontal no celular.
- **Formulários:** label sempre visível, erro por campo ligado via `aria-describedby`, `noValidate` (a validação é
  da API, exceto as regras de pagamento repetidas no front).
- **Confirmações:** `<dialog>` nativo (foco preso, Esc fecha) só para ações destrutivas (inativar, excluir,
  cancelar).
- **Logo:** por enquanto é a palavra “Vitrinni” em texto violeta, e o favicon é um “V” provisório. Ao receber o
  export, salvar em `src/assets/` e trocar o componente `Brand` em `src/components/Layouts.jsx`.
- Ícones: Bootstrap Icons.
