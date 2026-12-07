## Sistema de Empréstimos da Biblioteca do Campus

> Mini projeto final desenvolvido para a disciplina de **Tópicos Especiais II — Técnicas Avançadas de Programação**,
> consistindo em uma **API REST completa com persistência em banco de dados** para o gerenciamento de categorias,
> autores,
> livros, leitores, empréstimos e relatórios da biblioteca do campus.

---

### Tecnologias Utilizadas

- **Linguagem:** Java 21
- **Framework:** Spring Boot 4.1.2 (Spring Web MVC, Spring Validation, Spring Data JPA)
- **Banco de Dados:** H2 Database (persistido em arquivo local `./data/biblioteca`) com H2 Console
- **Migrations:** Flyway (`spring-boot-starter-flyway`)
- **Mapeamento e Produtividade:** MapStruct 1.6.3 e Lombok
- **Padronização de Erros:** RFC 9457 (`ProblemDetail`)

**Integrante:** Pedro Henrique Loriato

---

### Como Executar

#### Pré-requisitos

- **Git** instalado para clonar o repositório.
- **JDK 21** instalado e configurado na variável de ambiente `JAVA_HOME`.
- **Maven 3.9+** (ou o Maven Wrapper `./mvnw` disponível no ambiente).

#### Passos para Execução

1. Clone o repositório e acesse o diretório raiz do projeto pelo terminal:
   ```bash
   git clone https://github.com/PedroLoriato/mini-projeto-biblioteca.git
   cd biblioteca
   ```

2. Configure as credenciais do banco H2 via variáveis de ambiente ou em um arquivo `.env` na raiz do projeto (não
   versionado):
   ```properties
   DB_USER=sa
   DB_PASSWORD=
   ```

3. Execute a aplicação utilizando o Maven Wrapper (a partir de um banco vazio, o Flyway cria todo o esquema e insere os
   dados iniciais automaticamente):
    - **Linux / macOS:**
      ```bash
      ./mvnw spring-boot:run
      ```
    - **Windows (PowerShell ou CMD):**
      ```cmd
      .\mvnw.cmd spring-boot:run
      ```

4. A API estará disponível em `http://localhost:8080`.

#### Como Acessar o Console do H2

Com a aplicação em execução, acesse `http://localhost:8080/h2-console` no navegador e informe os seguintes dados:

| Campo         | Valor                                              |
|:--------------|:---------------------------------------------------|
| **JDBC URL**  | `jdbc:h2:file:./data/biblioteca`                   |
| **User Name** | Valor definido em `DB_USER` (ex.: `sa`)            |
| **Password**  | Valor definido em `DB_PASSWORD` (vazio por padrão) |

Exemplos de consultas úteis para inspeção no console:

```sql
SELECT *
FROM flyway_schema_history;
SELECT *
FROM categoria;
SELECT *
FROM autor;
SELECT *
FROM livro;
SELECT *
FROM livro_autor;
SELECT *
FROM leitor;
SELECT *
FROM emprestimo;
```

> **Observação:** A pasta `data/` está listada no `.gitignore` e não é versionada; os dados iniciais são carregados
> exclusivamente pelas migrations do Flyway (`V1`, `V2` e `V3`).

#### Testes com Postman

Para testar todos os cenários de sucesso, paginação, filtros, ordenação e erro (`400`, `404`, `409` e `422`), importe o
arquivo `postman/biblioteca.postman_collection.json` no Postman (variável `base_url` configurada para
`http://localhost:8080`).

---

### Lista de Endpoints

> Todas as listagens (`GET`) são paginadas no formato `PagedModel` (`content` + `page`), com `@PageableDefault`, limite
> máximo `max-page-size: 100` configurado em `application.yaml` e suporte a ordenação via `?sort=campo,asc|desc` (ex.:
> `?page=0&size=5&sort=titulo,asc`).

#### Categorias (`/categorias`)

| Método   | Endpoint           | Uso                                                           | Sucesso                    |
|:---------|:-------------------|:--------------------------------------------------------------|:---------------------------|
| `POST`   | `/categorias`      | Cadastra uma nova categoria (nome único).                     | `201 Created` + `Location` |
| `GET`    | `/categorias`      | Lista categorias paginadas e ordenáveis.                      | `200 OK`                   |
| `DELETE` | `/categorias/{id}` | Remove uma categoria, desde que não possua livros vinculados. | `204 No Content`           |

#### Autores (`/autores`)

| Método | Endpoint   | Uso                                                    | Sucesso                    |
|:-------|:-----------|:-------------------------------------------------------|:---------------------------|
| `POST` | `/autores` | Cadastra um novo autor (`nacionalidade` opcional).     | `201 Created` + `Location` |
| `GET`  | `/autores` | Lista autores paginados, com filtro opcional `?nome=`. | `200 OK`                   |

#### Livros (`/livros`)

| Método   | Endpoint       | Uso                                                                                                                          | Sucesso                    |
|:---------|:---------------|:-----------------------------------------------------------------------------------------------------------------------------|:---------------------------|
| `POST`   | `/livros`      | Cadastra um livro vinculado a uma categoria (`categoriaId`) e a um ou mais autores (`autoresIds`).                           | `201 Created` + `Location` |
| `GET`    | `/livros`      | Lista livros paginados com filtros dinâmicos opcionais (`?titulo=`, `?autor=`, `?categoriaId=`, `?disponivel=true\|false`).  | `200 OK`                   |
| `GET`    | `/livros/{id}` | Busca um livro específico com categoria e lista de autores.                                                                  | `200 OK`                   |
| `PUT`    | `/livros/{id}` | Atualiza os dados cadastrais, categoria, autores e recalcula a disponibilidade (validando `quantidadeTotal >= emprestados`). | `200 OK`                   |
| `DELETE` | `/livros/{id}` | Remove um livro do acervo, desde que não possua empréstimos ativos (ou histórico referenciado).                              | `204 No Content`           |

#### Leitores (`/leitores`)

| Método   | Endpoint         | Uso                                                                                               | Sucesso                    |
|:---------|:-----------------|:--------------------------------------------------------------------------------------------------|:---------------------------|
| `POST`   | `/leitores`      | Cadastra um novo leitor (`ALUNO` ou `PROFESSOR`) com endereço embutido.                           | `201 Created` + `Location` |
| `GET`    | `/leitores`      | Lista leitores paginados com filtros opcionais `?nome=`, `?tipo=` e `?ativo=true\|false`.         | `200 OK`                   |
| `GET`    | `/leitores/{id}` | Busca os dados completos de um leitor pelo ID.                                                    | `200 OK`                   |
| `PUT`    | `/leitores/{id}` | Atualiza os dados cadastrais e endereço de um leitor existente (preservando o status `ativo`).    | `200 OK`                   |
| `PATCH`  | `/leitores/{id}` | Ativa ou inativa um leitor (`{"ativo": true}` ou `{"ativo": false}`).                             | `204 No Content`           |
| `DELETE` | `/leitores/{id}` | Remove um leitor do sistema, desde que não possua empréstimos ativos (ou histórico referenciado). | `204 No Content`           |

#### Empréstimos (`/emprestimos`)

| Método | Endpoint                      | Uso                                                                                                    | Sucesso                    |
|:-------|:------------------------------|:-------------------------------------------------------------------------------------------------------|:---------------------------|
| `POST` | `/emprestimos`                | Realiza um empréstimo validando leitor ativo, disponibilidade, ausência de atrasos e limite de ativos. | `201 Created` + `Location` |
| `GET`  | `/emprestimos`                | Lista empréstimos paginados com filtros opcionais `?leitorId=` e `?status=ATIVO\|DEVOLVIDO`.           | `200 OK`                   |
| `GET`  | `/emprestimos/{id}`           | Busca os detalhes de um empréstimo pelo ID.                                                            | `200 OK`                   |
| `POST` | `/emprestimos/{id}/devolucao` | Registra a devolução, incrementa a disponibilidade do livro e calcula a multa por atraso.              | `200 OK`                   |
| `GET`  | `/emprestimos/atrasados`      | Lista empréstimos ativos com data prevista de devolução vencida (paginado).                            | `200 OK`                   |

#### Relatórios (`/relatorios`)

| Método | Endpoint                              | Uso                                                                                                                    | Sucesso  |
|:-------|:--------------------------------------|:-----------------------------------------------------------------------------------------------------------------------|:---------|
| `GET`  | `/relatorios/livros-mais-emprestados` | Ranking de livros por quantidade de empréstimos com parâmetro opcional `?limite=` (padrão `5`, intervalo `1` a `100`). | `200 OK` |

---

### Principais Decisões de Projeto

- **Uso de `@Query` (JPQL) em filtros mais complexos em vez de Query Methods:** Embora os query methods tenham sido
  usados nas consultas simples (`existsByIsbn`, `existsByEmailIgnoreCase`, `countByLeitorIdAndStatus`,
  `findByNomeContainingIgnoreCase`, entre outros), optou-se por `@Query` em JPQL com text blocks e parâmetros nomeados
  em filtros como `buscarAtrasados` e `existeAtrasoParaLeitor` no `EmprestimoRepository`. Como esses métodos combinam
  múltiplas condições (`leitorId`, `status` e comparação temporal com `dataPrevistaDevolucao`), escrevê-los como query
  methods geraria nomes excessivamente longos que quebravam (ou quase quebravam) a boa prática de nomenclatura de query
  methods (limite prático de até três condições), reduzindo a legibilidade. A mesma abordagem JPQL com projeção direta
  (`SELECT new ... LivroRanking(...)`) foi adotada no relatório de livros mais emprestados.
- **Evolução de esquema na `V3__status_leitor_e_indices.sql`:** Na migration V3 foi criada a coluna `ativo`
  (`BOOLEAN NOT NULL DEFAULT TRUE`) na tabela `leitor`, permitindo suspender/inativar leitores sem excluir registros nem
  perder o histórico de empréstimos. Junto a isso, foram implementados índices estratégicos nas tabelas (`emprestimo`,
  `livro`, `livro_autor`, `leitor` e `autor`) para otimizar filtros, verificações de atraso, chaves estrangeiras,
  ordenação e o ranking do relatório. Na API, essa evolução foi exposta por meio do filtro `?ativo=` em `GET /leitores`,
  do endpoint `PATCH /leitores/{id}` para ativar e inativar o leitor e de uma verificação de negócio no
  `EmprestimoService` que impede a realização de novos empréstimos para leitores inativos (`409 Conflict`).
- **Persistência com Spring Data JPA, Flyway e `ddl-auto: validate`:** Todo o esquema do banco (incluindo constraints
  `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE` e `CHECK`) é versionado exclusivamente em migrations do Flyway
  (`V1__criar_tabelas.sql`, `V2__dados_iniciais.sql` e `V3__status_leitor_e_indices.sql`). O Hibernate atua apenas em
  modo `validate`, com `spring.jpa.open-in-view: false`, garantindo que nenhum proxy `LAZY` seja resolvido fora da
  camada `Service`.
- **Entidades JPA sem `@Data`, tudo `LAZY` e N:N com entidade intermediária (`LivroAutor`):** Todas as entidades
  utilizam `@Getter`, `@Setter` e `@NoArgsConstructor` (evitando problemas de `equals`/`hashCode`/`toString` com proxies
  e coleções), enums mapeados com `EnumType.STRING`, `Endereco` como `@Embeddable`/`@Embedded` em `Leitor`,
  `@CreationTimestamp` em `criadoEm` e relacionamentos explicitamente `FetchType.LAZY`. A associação N:N entre `Livro` e
  `Autor` foi modelada com a entidade intermediária `LivroAutor` e restrição única `(livro_id, autor_id)`, seguindo a
  recomendação de boas práticas de mapeamento relacional.
- **Prevenção de N+1 e paginação segura (`PagedModel` + `Specifications`):** As listagens paginadas retornam
  `PagedModel` com `@PageableDefault` e `max-page-size` configurado. Os filtros opcionais de livros, leitores e
  empréstimos usam `JpaSpecificationExecutor` com `Specification.allOf()`. Para evitar o problema N+1, o
  `EmprestimoRepository` carrega `livro` e `leitor` com `@EntityGraph(attributePaths = {"livro", "leitor"})`, enquanto a
  listagem de livros carrega `categoria` via `@EntityGraph` e inicializa os autores da página em lote em uma segunda
  consulta JPQL (`IN :ids`), evitando paginação em memória pelo Hibernate.
- **Transações atômicas, dirty checking e controle de concorrência otimista (`@Version`):** Todos os Services possuem
  `@Transactional(readOnly = true)` na classe e `@Transactional` nos métodos de escrita, aproveitando o dirty checking
  para atualizar entidades gerenciadas sem chamadas redundantes a `save()`. A entidade `Livro` possui `@Version` na
  coluna `versao`, impedindo atualizações perdidas na disputa pelo último exemplar (RN14). Conflitos de concorrência
  (`ObjectOptimisticLockingFailureException`) e de integridade do banco (`DataIntegrityViolationException`) são tratados
  no `TratadorGlobalDeErros` como `409 Conflict` em formato RFC 9457 (`ProblemDetail`), sempre com mensagens genéricas
  que não expõem detalhes internos do banco.
- **Padrão Strategy no pacote `policy`:** As regras variáveis por `TipoLeitor` (prazo de devolução, limite de
  empréstimos ativos e valor diário de multa) permanecem encapsuladas na interface `PoliticaEmprestimo`, na classe base
  `PoliticaEmprestimoBase`, nas implementações `PoliticaAluno` e `PoliticaProfessor` e no `PoliticaEmprestimoResolver`,
  sem condicionais `if`/`switch` sobre o tipo e com parâmetros externalizados no `application.yaml`.
- **DTOs em `record`, MapStruct, `Clock` e utilitários:** A API nunca expõe entidades JPA; os contratos de entrada e
  saída são `record`s segregados por recurso e convertidos via MapStruct dentro da transação no `Service`. O bean
  `Clock` é injetado para manter determinismo tanto nos prazos/atrasos/multas de empréstimo quanto na validação de
  `anoPublicacao` futuro (`LivroService`, HTTP `422`). A pasta `util` centraliza operações reutilizáveis (`MoedaUtil`
  para precisão monetária, `TextoUtil` para normalização e padrões `LIKE`, e `UriUtil` para construção do cabeçalho
  `Location`).
