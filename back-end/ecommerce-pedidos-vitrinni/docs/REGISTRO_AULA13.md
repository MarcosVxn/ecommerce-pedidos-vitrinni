# Registro das decisões — Aula 13

## Políticas de exclusão

| Relacionamento | Política | Motivo |
|---|---|---|
| Pedido → ItemPedido | `ON DELETE CASCADE` / `orphanRemoval` | item é composição do pedido |
| Cliente → Pedido | `RESTRICT` | preserva histórico de vendas |
| Produto → ItemPedido | `RESTRICT` + `ativo=false` | pedidos antigos continuam apontando para o produto |
| Pedido pago | não excluir | cancelar conforme regra do domínio |

Produto é a exclusão lógica: todas as consultas do repositório público filtram
`ativo=true`. O schema usa `CHECK`, `UNIQUE`, `NOT NULL`, `DEFAULT` e chaves
estrangeiras.

## CRUD final

O CRUD final é fornecido pelos quatro `JpaRepository` da Aula 14:

- Produto: salvar, buscar por id/código/nome, listar ativos, inativar e reativar.
- Cliente: salvar, buscar por id/e-mail, listar e remover.
- Pedido: salvar, buscar, listar por cliente/situação e remover com bloqueio de
  pedido pago.
- ItemPedido: inserir, listar por pedido e remover pela composição do pedido.

## Transação

`PedidoService.finalizarPagamento` usa `@Transactional(rollbackFor = Exception.class)`
na camada de serviço. A persistência do pedido e itens ocorre em uma unidade JPA;
o cascade mantém a composição. O teste `RepositoryIT` confirma o caminho feliz.

## Escopo JDBC

O repositório inicial não possuía JDBC. A implementação foi migrada diretamente
para Spring Data JPA, conforme o estado final da Aula 14, para não manter uma
segunda implementação concorrente ou código JDBC morto. A validação contra um
O PostgreSQL nativo da máquina exige credenciais não fornecidas; schema, CRUD,
relacionamentos e cascade foram validados em PostgreSQL 18 efêmero via Docker.
