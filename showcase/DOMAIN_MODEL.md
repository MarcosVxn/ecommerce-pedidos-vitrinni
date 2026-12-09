# Modelo de Domínio

![Modelo de domínio](MEDIA/diagrama-dominio.png)

Fonte: `back-end/ecommerce-pedidos-vitrinni/src/main/java/com/ecommerce/pedidos/vitrinni/model/`.
Tudo abaixo foi lido no código; nada é planejado.

## Visão geral

```mermaid
classDiagram
    direction LR
    class Pessoa {
        <<sealed abstract>>
        -Long id
        -String nome
        -String documento
        +getIdentificacao()* String
    }
    class Cliente {
        <<entity>>
        -String email
        -String telefone
        -Endereco endereco
    }
    class Funcionario {
        -String matricula
        -Cargo cargo
    }
    class Endereco {
        <<embeddable>>
    }
    class Pedido {
        <<entity>>
        -int numero
        -int data
        -SituacaoPedido situacao
        +addItem(Produto, int)
        +removeItem(ItemPedido)
        +realizarPagamento(FormaPagamento, AutorizadorPagamento)
        +cancelarPedido()
        +calcularValorTotal() BigDecimal
    }
    class ItemPedido {
        <<entity>>
        -int quantidade
        -BigDecimal preco
        +calcularValorTotal() BigDecimal
    }
    class Produto {
        <<entity>>
        -String codigo
        -BigDecimal preco
        -int quantidadeEmEstoque
        -boolean ativo
        +baixarEstoque(int)
        +reporEstoque(int)
    }
    class FormaPagamento {
        <<sealed abstract>>
        -BigDecimal valorPagamento
        -LocalDate dataDoPagamento
        +processar(AutorizadorPagamento)*
    }
    class AutorizadorPagamento {
        <<interface>>
        +autorizar(FormaPagamento) boolean
    }
    Pessoa <|-- Cliente
    Pessoa <|-- Funcionario
    Cliente *-- Endereco
    Pedido "N" --> "1" Cliente
    Pedido "1" *-- "0..*" ItemPedido
    ItemPedido "N" --> "1" Produto
    Pedido ..> "0..1" FormaPagamento : transient
    FormaPagamento <|-- Pix
    FormaPagamento <|-- Boleto
    FormaPagamento <|-- CartaoCredito
    FormaPagamento ..> AutorizadorPagamento
```

## Entidades e objetos

| Classe | Tipo | Tabela | Papel |
|---|---|---|---|
| `Pessoa` | `sealed abstract`, `@MappedSuperclass` | — | Nome e documento validados; `getIdentificacao()` abstrato |
| `Cliente` | `@Entity` | `cliente` | Comprador; e-mail único, endereço embutido |
| `Funcionario` | classe de domínio | — | Matrícula e `Cargo`. **Não persistido nem exposto na API** |
| `Endereco` | `@Embeddable` | colunas de `cliente` | Valor sem identidade própria |
| `Produto` | `@Entity` | `produto` | Preço, estoque, ativo, imagem opcional |
| `Pedido` | `@Entity` | `pedido` | Raiz do agregado: itens, situação, pagamento |
| `ItemPedido` | `@Entity` | `item_pedido` | Quantidade e **preço copiado** do produto no momento da inclusão |
| `FormaPagamento` | `sealed abstract` | — (`@Transient` em `Pedido`) | Base de `Pix`, `Boleto`, `CartaoCredito` |
| `AutorizadorPagamento` | `@FunctionalInterface` | — | Ponto de extensão para aprovação do pagamento |
| Enums | `SituacaoPedido`, `TipoChavePix`, `BandeiraCartao`, `Cargo`, `SituacaoPagamento` | — | `SituacaoPagamento` está declarado, mas não é usado |

## Relacionamentos

| Relação | Tipo | Mapeamento | Integridade no banco |
|---|---|---|---|
| Cliente ▷ Pessoa, Funcionario ▷ Pessoa | Herança fechada (`sealed … permits`) | `@MappedSuperclass` | — |
| Cliente ◆ Endereco | Composição | `@Embedded` | colunas `NOT NULL` |
| Pedido → Cliente | Associação N:1 obrigatória | `@ManyToOne(optional = false)` | FK `ON DELETE RESTRICT` |
| Pedido ◆ ItemPedido | Composição 1:N | `@OneToMany(mappedBy, cascade = ALL, orphanRemoval = true)` | FK `ON DELETE CASCADE` |
| ItemPedido → Produto | Associação N:1 | `@ManyToOne` | FK `ON DELETE RESTRICT` |
| Pedido → FormaPagamento | Associação 0..1 | `@Transient` (não persistida) | — |
| Pix / Boleto / CartaoCredito ▷ FormaPagamento | Herança fechada | — | — |

Produtos não são apagados: `DELETE /produtos/{id}` marca `ativo = false`, o que preserva os itens de
pedidos antigos (a FK `RESTRICT` impediria a exclusão física).

## Invariantes (regras que o objeto garante sozinho)

### Produto
- Código e nome obrigatórios e aparados; preço `BigDecimal` **> 0**; estoque **≥ 0**.
- `imagemUrl` opcional: vazio vira `null`; se informada, precisa ser `http`/`https` com host e ≤ 1000 caracteres.
- `baixarEstoque(q)`: `q > 0` e `q ≤ estoque`, senão `EstoqueInsuficienteException` **sem alterar o saldo**.
- `reporEstoque(q)`: `q > 0`.

### Cliente / Pessoa / Endereco
- Nome obrigatório; documento só com dígitos e, no cliente, **CPF com 11 dígitos**.
- E-mail por expressão regular; telefone só com dígitos; endereço obrigatório.
- Endereço: campos obrigatórios, UF com 2 caracteres (normalizada em maiúsculas), CEP `00000-000` ou `00000000`.

### ItemPedido
- Produto obrigatório, quantidade **> 0**, preço **> 0**; total = `preco × quantidade`.
- Setters privados: depois de criado, o item não muda. `associarPedido()` é visível só no pacote `Order`.

### Pedido (raiz do agregado)
- Número **> 0** e imutável (setter privado); cliente obrigatório; nasce `ABERTO`.
- `getItens()` devolve `List.copyOf(...)`: quem está fora não altera a lista.
- Toda operação de mudança chama `validarPedidoAberto()`; pedido `PAGO` ou `CANCELADO` lança
  `PedidoInvalidoException`.
- `addItem(produto, q)`: cria o item com o **preço atual** do produto, baixa o estoque e só então adiciona.
- `removeItem(item)`: remove e repõe o estoque (existe no domínio; não há endpoint).
- `cancelarPedido()`: repõe o estoque de cada item e muda para `CANCELADO`.
- `calcularValorTotal()`: soma em `BigDecimal`.

### Pagamento
- `FormaPagamento`: valor > 0 e data obrigatórios; `validarAutorizacao()` é `final` e lança
  `PagamentoRecusadoException` se o autorizador negar.
- `Pix`: chave conforme o tipo — CPF 11 dígitos, telefone 10–11 dígitos, e-mail com `@`
  (CNPJ não tem validação de formato no backend).
- `Boleto`: código de barras com 44 dígitos; vencimento obrigatório e não anterior a hoje.
- `CartaoCredito`: 16 dígitos, guardado **mascarado** (`**** **** **** 1234`); bandeira obrigatória;
  1 a 12 parcelas; criado por fábrica estática `criar(...)` (construtor `protected`).

## Ciclo de vida do pedido

![Fluxo do pedido](MEDIA/diagrama-fluxo-pedido.png)

```mermaid
stateDiagram-v2
    [*] --> ABERTO: new Pedido(numero, cliente, data)
    ABERTO --> ABERTO: addItem (baixa estoque) / removeItem (repõe)
    ABERTO --> PAGO: realizarPagamento(forma, autorizador)
    ABERTO --> CANCELADO: cancelarPedido() (repõe estoque)
    PAGO --> [*]
    CANCELADO --> [*]
```

Sequência de `realizarPagamento` (ordem do código):

1. `validarPedidoAberto()` → `PedidoInvalidoException` (409)
2. `validarFormaPagamento()` → `IllegalArgumentException` (400)
3. `validarItens()` — pedido vazio → `PedidoInvalidoException` (409)
4. `validarValorPagamento()` — `compareTo` com o total; diferente → `IllegalArgumentException` (400)
5. `formaPagamento.processar(autorizador)` → `PagamentoRecusadoException` (409) se negado
6. guarda a forma de pagamento e muda para `PAGO`

Como o valor é validado antes do passo 5, um pagamento com valor errado nunca chega ao autorizador —
`PedidoTest` verifica isso com `verifyNoInteractions(autorizador)`. Se o autorizador recusar, o pedido
continua `ABERTO`.

## Exceções de domínio

Todas estendem `ECommerceException` (checked), o que obriga quem chama a tratar o caso de negócio:

| Exceção | Quando | HTTP |
|---|---|---|
| `EstoqueInsuficienteException` | quantidade > estoque | 409 |
| `PedidoInvalidoException` | operação em pedido encerrado, pagamento sem itens | 409 |
| `PagamentoRecusadoException` | autorizador nega | 409 |
| `ProdutoNaoEncontrado`, `ClienteNaoEncontradoException`, `PedidoNaoEncontradoException` | busca sem resultado | 404 |

Dados de entrada inválidos usam `IllegalArgumentException` (unchecked) → 400.

## Decisões e limites do modelo atual

- **Pagamento não é persistido.** `formaPagamento` é `@Transient`; após a resposta, a única evidência é
  `situacao = PAGO`. `SituacaoPagamento` (PENDENTE, APROVADO, RECUSADO, ESTORNADO) não é usado.
- **Data do pedido é `int` no formato AAAAMMDD**, sem validação de calendário.
- **Número do pedido é escolhido por quem chama a API** (único no banco); o frontend usa “maior + 1”.
- **Sem controle de concorrência** (`@Version` ou lock) sobre o estoque: dois pedidos simultâneos para o
  mesmo produto podem sobrescrever a baixa um do outro.
- `Funcionario` e `Cargo` existem só no domínio (herança de `Pessoa`), sem persistência nem endpoints.
- `Pedido` e `ItemPedido` não sobrescrevem `equals`/`hashCode`; a remoção de item usa identidade de objeto.
