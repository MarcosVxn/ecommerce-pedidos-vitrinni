# Documentação da API — Aula 15

Base local: `http://localhost:8080`

## Contrato

| Método | Endpoint | Resultado |
|---|---|---|
| GET | `/produtos` | Lista produtos ativos — 200 |
| GET | `/produtos/{id}` | Busca produto — 200/404 |
| POST | `/produtos` | Cria produto — 201 + `Location` |
| PUT | `/produtos/{id}` | Substitui produto — 200 |
| DELETE | `/produtos/{id}` | Inativa produto — 204 |
| GET | `/clientes` | Lista clientes — 200 |
| GET | `/clientes/{id}` | Busca cliente — 200/404 |
| POST | `/clientes` | Cria cliente — 201 + `Location` |
| PUT | `/clientes/{id}` | Substitui cliente — 200 |
| PATCH | `/clientes/{id}` | Atualiza e-mail — 200 |
| DELETE | `/clientes/{id}` | Remove cliente — 204/409 |
| GET | `/pedidos` | Lista pedidos, com filtros `clienteId`/`situacao` |
| GET | `/pedidos/{id}` | Busca pedido — 200/404 |
| GET | `/clientes/{id}/pedidos` | Lista pedidos do cliente — 200 |
| POST | `/pedidos` | Cria pedido — 201 + `Location` |
| POST | `/pedidos/{id}/itens` | Adiciona item — 201 |
| POST | `/pedidos/{id}/pagamento` | Paga pedido — 200 |
| POST | `/pedidos/{id}/cancelamento` | Cancela pedido — 200 |

Pagamento é uma ação representada por sub-recurso; a forma enviada em
`PagamentoRequest` pode ser `PIX`, `BOLETO` ou `CARTAO`.

## DTOs e erros

Controllers recebem e devolvem Records em `dto/request` e `dto/response`; entidades
JPA não fazem parte do contrato público. Validações usam Bean Validation.

Erros seguem o formato:

```json
{
  "status": 409,
  "erro": "Conflito",
  "mensagem": "Estoque insuficiente",
  "caminho": "/pedidos/1/itens",
  "instante": "2026-11-27T22:00:00Z"
}
```

`400` representa entrada inválida, `404` recurso inexistente, `409` conflito de
negócio/integridade e `500` falha inesperada, sem stack trace ou SQL na resposta.

## CI/CD

O workflow `.github/workflows/ci.yml` roda em push e Pull Request para `main`,
configura Java 25, executa `mvn -B verify` e publica JaCoCo e o JAR como artefatos.
Os testes de persistência usam H2; a conexão PostgreSQL de produção continua
configurada por `DB_URL`, `DB_USER` e `DB_PASSWORD`.

## Limitações

O domínio atual não possui gateway de pagamento. O endpoint usa o autorizador
didático aprovado existente; substituir por integração externa antes de produção.
Autenticação, autorização e JWT não fazem parte desta aula.
