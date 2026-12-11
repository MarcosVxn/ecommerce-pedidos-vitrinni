# Vitrinni — Sistema de Gestão de Pedidos (E-commerce)

> Projeto integrador da Unidade Curricular **Desenvolvimento Back-end**  
> Curso Superior de Tecnologia em Análise e Desenvolvimento de Sistemas — Turma CSTADS601

## Equipe / Squad — Vitrinni

| Nome | Papel na Aula 01 |
|---|---|
| Marcos Vinicius | Integrante |
| Mikael Levi | Responsável do dia |

## Matriz de Contribuições

| Integrante | Aulas / Módulos sob responsabilidade | Classes e arquivos principais | Evidências (Git / GitHub) | O que demonstra na apresentação |
|---|---|---|---|---|
| **Mikael Levi** | Aulas 01, 05, 06 e 08 (Estruturação inicial, Encapsulamento, Herança e Polimorfismo de Pagamentos) + Front-end (Extra) | `Pessoa`, `Cliente`, `Funcionario`, `FormaPagamento`, `AutorizadorPagamento`, `Pix`, `CartaoCredito`, `Boleto`, `Pedido` e `frontend/` | Commits iniciais, organização do repositório/documentação e commits nas branches de modelagem/pagamentos | Hierarquia de herança (`Pessoa` e `FormaPagamento`) e pagamento polimórfico do pedido sem `instanceof` |
| **Marcos Vinicius** | Aulas 02–04, 07, 09–14 (Fluxo Git/PRs, Domínio base, Relacionamentos, Exceções, Testes JUnit/JaCoCo, Persistência e Spring Boot) | `Produto`, `ItemPedido`, `PedidoUtils`, `ECommerceException`, `EstoqueInsuficienteException`, `PagamentoRecusadoException`, `ClienteRepository`, `ProdutoRepository`, `PedidoRepository`, `PedidoService` e suíte de testes | Commits nas branches de domínio, exceções, testes e Spring Boot; abertura e revisão de Pull Requests | Subida da aplicação (`mvn spring-boot:run`), conferência no banco (`SELECT`), cenário de erro tratado, arquitetura e testes/JaCoCo |

---

## Diário de Bordo

#### DIA 01 — 07/08/26

| Nome | Papel na Aula 01 |
|---|---|
| Marcos Vinicius | |
| Mikael Levi | Responsável do dia |

Introdução ao GitHub e organização inicial do projeto. Criação do repositório e configuração da branch `main`. Configuração de regras de proteção da branch `main`. Estruturação inicial do projeto e realização do primeiro commit.

---

#### DIA 02 — 14/08/26

| Nome | Papel na Aula 02 |
|---|---|
| Marcos Vinicius | Responsável do dia |
| Mikael Levi | |

Introdução ao fluxo de trabalho com branches no Git. Criação e gerenciamento de branches para desenvolvimento. Aprendizado e aplicação do fluxo de Pull Requests. Criação do primeiro Pull Request e revisão das alterações junto ao professor.

---

#### DIA 03 — 21/08/26

| Nome | Papel na Aula 03 |
|---|---|
| Marcos Vinicius | Responsável do dia |
| Mikael Levi | |

Revisão de conceitos básicos da linguagem Java, incluindo bibliotecas, métodos e o uso de `.equals()`. Introdução à criação e organização de classes no projeto. Desenvolvimento da classe `Pedido` em Java. Implementação dos métodos relacionados à classe `Pedido`.

---

#### DIA 04 — 28/08/26

| Nome | Papel na Aula 04 |
|---|---|
| Marcos Vinicius | |
| Mikael Levi | Responsável do dia |

Criação das classes `Produto`, `Cliente`, `ItemPedido` e `Pedido`, aplicando conceitos de POO, encapsulamento, construtores e métodos para representar o sistema de pedidos.

---

#### DIA 05 — 04/09/26

| Nome | Papel na Aula 05 |
|---|---|
| Marcos Vinicius | |
| Mikael Levi | Responsável do dia |

Criação das classes `Cliente` e `Pessoa`, aplicando conceitos de encapsulamento e herança.

---

#### DIA 06 — 11/09/26

| Nome | Papel na Aula 06 |
|---|---|
| Marcos Vinicius | |
| Mikael Levi | Responsável do dia |

Hierarquia de pagamentos abstrata (`FormaPagamento`), filhas concretas (`CartaoCredito`, `Boleto`, `Pix`), complemento de `Pessoa` (`Funcionario`), polimorfismo, diagrama draw.io e justificativas de recusa de herança.

---

#### DIA 07 — 18/09/26

| Nome | Papel na Aula 07 |
|---|---|
| Marcos Vinicius | |
| Mikael Levi | Responsável do dia |

Implementação dos relacionamentos entre as classes do sistema, utilizando associação, agregação e composição, além das multiplicidades e validações necessárias para garantir o funcionamento correto dos pedidos.

---

#### DIA 08 — 25/09/26

| Nome | Papel na Aula 08 |
|---|---|
| Marcos Vinicius | |
| Mikael Levi | Responsável do dia |

Desenvolvimento do módulo de pagamento polimórfico, com criação da interface `AutorizadorPagamento` e implementação dos métodos de processamento, comprovante e descrição nas classes `Pix`, `Boleto` e `CartaoCredito`. Integração das formas de pagamento com a classe `Pedido`, aplicação de sobrecarga de métodos e utilização do polimorfismo para permitir a inclusão de novas formas de pagamento sem alterar o código existente.

---

#### DIA 09 — 02/10/26

| Nome | Papel na Aula 09 |
|---|---|
| Marcos Vinicius | |
| Mikael Levi | Responsável do dia |

Implementação do tratamento de exceções no sistema, com criação de exceções personalizadas para situações como estoque insuficiente (`EstoqueInsuficienteException`) e pagamento recusado (`PagamentoRecusadoException`). Aplicação de validações nos cadastros, pedidos e pagamentos, definição de critérios para exceções checked e unchecked e tratamento de erros nas camadas adequadas, garantindo mensagens claras para o usuário e maior confiabilidade do sistema.

---

#### DIA 10 — 06/10/26

| Nome | Papel na Aula 10 |
|---|---|
| Marcos Vinicius | |
| Mikael Levi | Responsável do dia |

Implementação da suíte de testes unitários do sistema utilizando JUnit 5. Criação de testes para as classes de domínio, contemplando cenários de sucesso e falha, incluindo as exceções definidas na Aula 09. Utilização de `@BeforeEach`, `@DisplayName` e `assertThrows`, atingindo a cobertura mínima exigida das classes de domínio.

---

#### DIA 11 — 16/10/26

| Nome | Papel na Aula 11 |
|---|---|
| Marcos Vinicius | Responsável do dia |
| Mikael Levi | |

Implementação da suíte de testes de integração com JUnit 5 e Mockito para validar a comunicação entre serviços, repositórios e regras de negócio. Geração e análise do relatório de cobertura de código com JaCoCo, garantindo o cumprimento da meta mínima de 70% de cobertura registrada em `RELATORIO_COBERTURA_AULA11.md`.

---

#### DIA 12 — 23/10/26

| Nome | Papel na Aula 12 |
|---|---|
| Marcos Vinicius | Responsável do dia |
| Mikael Levi | |

Implementação da camada de persistência em banco de dados relacional, configuração da conexão via variáveis de ambiente (`DB_URL`, `DB_USER`, `DB_PASSWORD`), definição da estrutura das tabelas (`schema.sql`) com chaves primárias, estrangeiras e restrições (`CHECK`, `UNIQUE`, `NOT NULL`), além das operações de criação (`Create`) e consulta (`Read`).

---

#### DIA 13 — 30/10/26

| Nome | Papel na Aula 13 |
|---|---|
| Marcos Vinicius | Responsável do dia |
| Mikael Levi | |

Conclusão das operações de persistência com atualização (`Update`), exclusão (`Delete`), controle transacional na finalização de pedidos e definição das políticas de exclusão (`CASCADE`, `RESTRICT` e exclusão lógica com `ativo=false` para produtos). Organização do acesso a dados seguindo o padrão Repository, documentado em `REGISTRO_AULA13.md`.

---

#### DIA 14 — 06/11/26

| Nome | Papel na Aula 14 |
|---|---|
| Marcos Vinicius | Responsável do dia |
| Mikael Levi | |

Migração da aplicação para o ecossistema Spring Boot, mapeamento das classes de domínio como entidades JPA, criação dos repositórios Spring Data (`ClienteRepository`, `ProdutoRepository`, `PedidoRepository`, `ItemPedidoRepository`), injeção de dependências por construtor e controle transacional com `@Transactional` na camada de serviço, registrado em `REGISTRO_MIGRACAO_AULA14.md`.

---

#### DIA 15 — 13/11/26

| Nome | Papel na Aula 15 |
|---|---|
| Marcos Vinicius | Responsável do dia |
| Mikael Levi | |

Desenvolvimento e exposição da API REST com `ClienteController`, `ProdutoController` e `PedidoController`, padronização de DTOs de entrada e saída, tratamento global de exceções com `GlobalExceptionHandler`, criação da coleção Postman, containerização com `Dockerfile` e configuração do pipeline de integração contínua (CI) no GitHub Actions (`DOCUMENTACAO_API_AULA15.md`).

---

#### DIA 16 — 20/11/26

| Nome | Papel na Aula 16 |
|---|---|
| Marcos Vinicius | Responsável do dia |
| Mikael Levi | |

Integração completa entre a API REST do back-end e a aplicação front-end em React + Vite + Bootstrap (loja e painel administrativo), revisão final da documentação técnica do repositório e apresentação final do projeto integrador.

---

## Sobre o Projeto

_(Uma equipe de desenvolvimento recebeu a demanda de construir um sistema de gestão de pedidos para um e-commerce, contemplando cadastro de produtos, clientes, pedidos e processamento de pagamentos.)_

## Funcionalidades previstas

- [x] Cadastro e gerenciamento de produtos
- [x] Cadastro e gerenciamento de clientes
- [x] Criação e gerenciamento de pedidos
- [x] Processamento de pagamentos (cartão, boleto, Pix)
- [x] Testes automatizados (unitários e de integração)
- [x] Pipeline de CI/CD
- [x] API REST para consumo por um front-end

## Tecnologias

- Java 25
- Spring Boot (Spring Web, Spring Data JPA, Bean Validation)
- Maven
- PostgreSQL / H2 Database
- JUnit 5 / Mockito / JaCoCo
- Git / GitHub / GitHub Actions
- Docker
- React / Vite / Bootstrap (Front-end)

## Estrutura de pastas

```text
ecommerce-pedidos-vitrinni/
├── .github/
│   └── workflows/
│       └── ci.yml
├── back-end/
│   └── ecommerce-pedidos-vitrinni/
│       ├── docs/
│       │   ├── postman/
│       │   │   └── Vitrinni_API.postman_collection.json
│       │   ├── DOCUMENTACAO_API_AULA15.md
│       │   ├── GUIA_API_FRONTEND.md
│       │   ├── PLANO_DE_TESTES.md
│       │   ├── REGISTRO_AULA13.md
│       │   ├── REGISTRO_MIGRACAO_AULA14.md
│       │   └── RELATORIO_COBERTURA_AULA11.md
│       ├── src/
│       │   ├── main/
│       │   │   ├── java/com/ecommerce/pedidos/vitrinni/
│       │   │   │   ├── controller/
│       │   │   │   ├── dto/
│       │   │   │   │   ├── request/
│       │   │   │   │   └── response/
│       │   │   │   ├── exceptions/
│       │   │   │   ├── model/
│       │   │   │   │   ├── Client/
│       │   │   │   │   ├── Employee/
│       │   │   │   │   ├── Order/
│       │   │   │   │   ├── Payment/
│       │   │   │   │   └── Product/
│       │   │   │   ├── repository/
│       │   │   │   ├── service/
│       │   │   │   └── EcommercePedidosVitrinniApplication.java
│       │   │   └── resources/
│       │   │       ├── application.properties
│       │   │       ├── application-demo.properties
│       │   │       ├── application-dev.properties
│       │   │       ├── application-test.properties
│       │   │       ├── demo-data.sql
│       │   │       └── schema.sql
│       │   └── test/
│       │       └── java/
│       ├── Dockerfile
│       └── pom.xml
├── frontend/
└── README.md

## Como rodar o projeto

### Back-end

Entre na pasta do back-end e execute a aplicação via Maven:

```powershell
cd back-end/ecommerce-pedidos-vitrinni
mvn spring-boot:run
```

Para rodar em modo de demonstração (sem precisar configurar PostgreSQL):

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Para rodar os testes automatizados e gerar o relatório de cobertura do JaCoCo:

```powershell
mvn clean test
```

### Front-end

Loja e painel administrativo (React + Vite + Bootstrap) em [`frontend/`](frontend/). Com o backend rodando em `http://localhost:8080`:

```powershell
cd frontend
npm install
npm run dev   # http://localhost:5173 (loja) e http://localhost:5173/admin (painel)
```

Configuração, proxy e alternativa sem PostgreSQL: [frontend/README.md](frontend/README.md) · telas × endpoints: [frontend/docs/TELAS_E_ENDPOINTS.md](frontend/docs/TELAS_E_ENDPOINTS.md).

## Roadmap do projeto (por aula)

| Aula | Entrega | Status |
|---|---|---|
| 01 | Repositório criado, estruturado, com README e commit inicial | **OK** |
| 02 | Fluxo de branches e primeiro Pull Request revisado | **OK** |
| 03 | Classe utilitária (Utils) do domínio | **OK** |
| 04 | Classes de domínio inicial (Produto, Cliente, Pedido, ItemPedido) | **OK** |
| 05 | Encapsulamento e abstração aplicados | **OK** |
| 06 | Hierarquia de formas de pagamento (herança) | **OK** |
| 07 | Relacionamentos entre classes do domínio | **OK** |
| 08 | Módulo de pagamento polimórfico | **OK** |
| 09 | Tratamento de exceções | **OK** |
| 10 | Suíte de testes unitários | **OK** |
| 11 | Suíte de testes de integração + relatório de cobertura | **OK** |
| 12 | Persistência: conexão, Create e Read | **OK** |
| 13 | Persistência: Update, Delete e padrão DAO/Repository | **OK** |
| 14 | Migração para Spring Boot | **OK** |
| 15 | API REST + pipeline CI/CD | **OK** |
| 16 | Entrega final, documentação e apresentação | **OK** |

## Combinado da equipe (ética e convivência)

- Manter uma comunicação clara e respeitosa entre os integrantes da equipe.
- Criar branches e Pull Requests para organizar e revisar as alterações antes de integrá-las à `main`.
- Cumprir as tarefas definidas para cada aula e comunicar a equipe sobre eventuais dificuldades ou atrasos.

## Decisão da equipe

A equipe decidiu utilizar o **GitHub Wiki** como uma forma de facilitar o entendimento e a consulta do projeto. A Wiki será utilizada para reunir informações importantes sobre o funcionamento do sistema, organização do código, decisões tomadas durante o desenvolvimento e outras informações que possam ajudar novos integrantes ou pessoas que queiram conhecer o projeto de maneira mais simples.

Também optamos pela utilização do **GitHub Projects** para melhorar a organização das atividades da equipe. Através dele, será possível dividir as tarefas em Issues e Tasks, definir responsáveis e acompanhar o andamento do desenvolvimento de forma mais organizada.

Essa organização foi importante tanto para o desenvolvimento atual do **back-end** quanto para a futura implementação do **front-end**, permitindo que as duas partes do projeto possam evoluir de forma mais organizada e que cada integrante visualizasse suas responsabilidades e o progresso do projeto.

## Licença

Projeto acadêmico — Faculdade de Tecnologia SENAI "Antonio Adolpho Lobbe".
