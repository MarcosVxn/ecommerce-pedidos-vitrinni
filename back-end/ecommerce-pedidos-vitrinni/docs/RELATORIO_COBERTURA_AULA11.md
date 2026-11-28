# Relatório de cobertura — Aula 11

## Identificação

| Campo | Valor |
|---|---|
| Branch | `feature/aulas-10-14` |
| JaCoCo | `0.8.14` |
| Mockito | `5.17.0`, herdado pelo `spring-boot-starter-test` |
| Java | `25.0.2` |
| Data | `2026-11-27` |

## Retrato inicial

Baseline medida com `mvn clean test -Dtest=*Test`, antes dos testes `*IT`:

| Métrica | Valor |
|---|---:|
| Testes | 32 |
| Linhas do projeto | 37,16% |
| Ramos do projeto | 48,67% |

O projeto completo inclui a classe demonstrativa `model.Payment.App` (439 linhas
não executadas) e os serviços JPA ainda sem testes unitários nessa etapa.

## Retrato final

Medido pelo `target/site/jacoco/jacoco.csv` após `mvn clean test`:

| Conjunto | Linhas | Ramos | Classes |
|---|---:|---:|---:|
| `model.*`, excluindo `Payment.App` | 89,98% | 74,36% | 16 |
| Projeto completo | 44,75% | 57,08% | 29 |

## Fluxos cobertos

1. Cadastro e consulta de Produto/Cliente, duplicidade e não encontrado.
2. Pedido com item, baixa de estoque, total e pagamento aprovado.
3. Pagamento recusado preservando pedido aberto, forma nula e estoque.
4. Pedido sem itens e estoque insuficiente sem efeitos parciais.
5. Cancelamento com reposição e bloqueio de operações após encerramento.
6. Persistência JPA com H2, cascade de itens e filtro de Produto inativo.

## Dublês

`Produto`, `Cliente`, `Pedido`, `ItemPedido` e formas de pagamento são reais.
O único colaborador substituído é `AutorizadorPagamento`, com lambda ou mock
Mockito, por representar a integração externa.

## Lacunas conscientes

- `Payment.App` é demonstração manual e não foi coberta artificialmente.
- Serviços JPA têm cobertura indireta de repositórios; não foi criada uma suíte
  extensa de mocks apenas para elevar a porcentagem.
- PostgreSQL 18 efêmero foi validado; a instância nativa depende de credenciais e
  não foi declarada aprovada.
