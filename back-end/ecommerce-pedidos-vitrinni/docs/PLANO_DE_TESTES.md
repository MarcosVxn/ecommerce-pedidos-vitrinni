# Plano de testes

## Escopo

O conjunto principal cobre as regras de `model.*` do domínio, com `Payment.App`
excluído por ser uma classe demonstrativa. Os testes usam JUnit 5, objetos reais
do domínio e Mockito apenas para o autorizador externo.

## Suíte

| Grupo | Testes | Cenários |
|---|---:|---|
| Produto | 6 | criação, estoque, reposição e validações |
| Cliente/Funcionário | 7 | dados válidos, normalização e validações |
| ItemPedido | 4 | criação, total e validações |
| Pedido | 12 | itens, estoque, pagamento, cancelamento e estados finais |
| Pagamentos | 6 | Pix, boleto, cartão, aprovação e recusa |
| Serviços em memória | 2 | cadastro, duplicidade, consulta e não encontrado |
| Repositórios JPA/H2 | 3 | persistência, cascade e soft delete |

## Execução

```text
mvn clean test
```

Resultado final: 40 testes, 0 falhas, 0 erros, 0 testes ignorados, BUILD SUCCESS.

As datas dos testes são relativas a `LocalDate.now()` e os valores monetários são
comparados por valor numérico, evitando dependência de escala de `BigDecimal`.
