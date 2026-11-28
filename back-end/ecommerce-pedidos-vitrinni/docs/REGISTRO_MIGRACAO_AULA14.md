# Registro de migração — Aula 14

## Identificação

| Campo | Valor |
|---|---|
| Branch | `feature/aulas-10-14` |
| Spring Boot | `3.5.16` |
| Java | `25.0.2` |
| SGBD alvo | PostgreSQL 18 |
| Banco de teste | H2 `2.3.232` |

## Resultado

- Parent Spring Boot mesclado ao `pom.xml` existente, preservando groupId,
  artifactId, versão e Java 25.
- `spring-boot-starter-web`, Data JPA, Validation e PostgreSQL foram adicionados.
- Produto, Cliente, Pedido e ItemPedido viraram entidades JPA com construtor
  protegido, ids gerados, `BigDecimal` com precisão/escala e enums em string.
- Repositórios Spring Data foram criados por entidade.
- Serviços usam injeção por construtor, dependências `final` e transação na
  camada de serviço.
- `spring.jpa.hibernate.ddl-auto=validate`; nenhum `update` foi usado.
- Configuração de banco usa `DB_URL`, `DB_USER` e `DB_PASSWORD`; não há senha
  versionada.

## Relacionamentos

`Pedido → Cliente` é `ManyToOne` lazy; `Pedido → ItemPedido` é `OneToMany`
lazy com cascade/orphan removal; `ItemPedido → Produto` é `ManyToOne` lazy.
Não há cascade para Cliente ou Produto.

## Evidências

| Comando | Resultado |
|---|---|
| `mvn validate` | BUILD SUCCESS |
| `mvn clean test` | 40 testes, BUILD SUCCESS |
| `mvn spring-boot:run -Dspring-boot.run.profiles=test -Dspring-boot.run.useTestClasspath=true` | aplicação iniciou com H2 e encerrou normalmente |
| PostgreSQL 18 + `schema.sql` via Docker | schema, constraints, relacionamentos, CRUD SQL e cascade aprovados |
| `mvn spring-boot:run` com `DB_URL` em PostgreSQL 18 | conexão JDBC, `ddl-auto=validate` e inicialização aprovadas |

## Pendências

- A instância PostgreSQL nativa na porta 5432 está ativa, mas recusou conexão sem
  senha; a validação integral foi feita no PostgreSQL 18 efêmero via Docker.
- Revisão por colega, PR, merge e checklist docente não foram simulados.
- A API REST e os demais itens da Aula 15 não foram implementados.
