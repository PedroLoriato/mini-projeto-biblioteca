# Changelog

Todas as mudanças notáveis neste projeto serão documentadas neste arquivo.

O formato é baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/),
e este projeto adere ao [Versionamento Semântico](https://semver.org/lang/pt-BR/).

## [2.0.0] - 2026-12-06

### Adicionado

- Persistência relacional com **Spring Data JPA**, **Hibernate** (`ddl-auto: validate`), banco **H2 em arquivo** (com
  console web em `/h2-console`) e migrations versionadas via **Flyway**:
    - `V1__criar_tabelas.sql`: schema relacional completo (`categoria`, `autor`, `livro`, `livro_autor`, `leitor` e
      `emprestimo`) com chaves estrangeiras, unicidades e restrições `CHECK`.
    - `V2__dados_iniciais.sql`: carga inicial de categorias, autores, livros, leitores e empréstimos (incluindo
      empréstimo em atraso).
    - `V3__status_leitor_e_indices.sql`: coluna `ativo` em `leitor` e índices de desempenho nas colunas mais filtradas.
- Módulo de **Categorias** (`/categorias`) com cadastro, listagem paginada e remoção bloqueada quando houver livros
  vinculados.
- Módulo de **Autores** (`/autores`) com cadastro e listagem paginada com filtro por nome (`?nome=`).
- Módulo de **Relatórios** (`/relatorios`) com projeções JPQL (`SELECT new`):
    - `GET /relatorios/livros-mais-emprestados` (com parâmetro `?limite=`).
    - `GET /relatorios/leitores-com-atraso`.
    - `GET /relatorios/multas-por-leitor`.
- Controle de status para **Leitores** com flag `ativo`, filtro `?ativo=` em `GET /leitores`, endpoint
  `PATCH /leitores/{id}` para ativação/inativação e bloqueio de novos empréstimos para leitores inativos (`422`).
- Endereço embutido (`@Embedded` / `Endereco`) em **Leitores** (`logradouro`, `cidade`, `uf` e `cep`) com Bean
  Validation.
- Controle de concorrência otimista em `Livro` com `@Version` (`versao`) e tratamento de conflito simultâneo (`409`).
- Paginação e ordenação padronizadas com `Pageable`, `PagedModel` (`pageSerializationMode = VIA_DTO`) e filtros
  dinâmicos com **JPA Specifications** (`LivroSpecs`, `LeitorSpecs` e `EmprestimoSpecs`).
- Mapeamento automático entre entidades e DTOs com **MapStruct** (`AutorMapper`, `CategoriaMapper`, `EmprestimoMapper`,
  `EnderecoMapper`, `LeitorMapper` e `LivroMapper`).
- Utilitários compartilhados (`TextoUtil`, `MoedaUtil` e `UriUtil`) e anotações de nulidade JSpecify (`@NullMarked` e
  `@Nullable`).

### Alterado

- **Breaking Change:** todos os endpoints de listagem (`/categorias`, `/autores`, `/livros`, `/leitores`,
  `/emprestimos` e `/emprestimos/atrasados`) passaram a retornar respostas paginadas no formato `PagedModel`
  (`content` e `page`).
- **Breaking Change:** `LivroRequest` e `LivroResponse` passaram a operar com `categoriaId`/`categoria`,
  `autoresIds`/`autores` (relacionamento N:N via `LivroAutor`) e `criadoEm`.
- **Breaking Change:** `LeitorRequest` e `LeitorResponse` passaram a incluir `endereco`, `criadoEm` e `ativo`.
- **Breaking Change:** `EmprestimoResponse` passou a expor o enum `status` (`ATIVO` e `DEVOLVIDO`), e `GET /emprestimos`
  substituiu o filtro `?ativos=` por `?status=`.
- Repositórios migrados para `JpaRepository` e `JpaSpecificationExecutor`, utilizando `@EntityGraph`, `JOIN FETCH` e
  queries JPQL dedicadas para evitar consultas N+1 e manter nomes de métodos legíveis.
- Padrão **Strategy** de políticas de empréstimo refatorado com `PoliticaEmprestimoBase` para centralizar a lógica
  comum entre `PoliticaAluno` e `PoliticaProfessor`.
- `TratadorGlobalDeErros` expandido para tratar concorrência otimista (`409`), violação de integridade no banco (`409`),
  violações de constraints em parâmetros (`400`), ordenação inválida (`400`) e argumentos inválidos (`400`).
- `README.md` atualizado com instruções do banco H2, todos os novos endpoints/filtros e seção de decisões técnicas;
  coleção Postman (`postman/biblioteca.postman_collection.json`) expandida para 90 requisições em 6 pastas cobrindo
  casos de sucesso e erro.

### Corrigido

- Validação na atualização de livros para impedir `quantidadeTotal` menor que o número de exemplares atualmente
  emprestados, recalculando `quantidadeDisponivel` com segurança.
- Consistência do estoque inicial na migration `V2__dados_iniciais.sql` em relação aos empréstimos ativos
  pré-carregados.
- Validações de IDs positivos (`@Positive`), remoção de imports com wildcard (`.*`) e uso explícito do carregamento em
  lote de autores na paginação de livros.

### Removido

- Camada `domain` anterior e repositórios em memória (`*RepositoryEmMemoria`), substituídos pelas entidades JPA e
  repositórios Spring Data JPA.
- `CargaInicialConfig` (`CommandLineRunner`), substituída pela migration Flyway `V2__dados_iniciais.sql`.

## [1.0.0] - 2026-11-18

### Adicionado

- CRUD completo para gerenciamento de **Livros** (`/livros`), com cálculo dinâmico de `quantidadeDisponivel`, validação
  de ano de publicação via `Clock` e filtros por autor e disponibilidade.
- CRUD completo para gerenciamento de **Leitores** (`/leitores`), utilizando o enum `TipoLeitor` (`ALUNO` e `PROFESSOR`)
  e bloqueio de remoção quando há empréstimos ativos.
- Módulo de **Empréstimos** (`/emprestimos`) com registro de empréstimos, devoluções, cálculo automático de multas e
  consulta de empréstimos em atraso.
- Padrão **Strategy** (`PoliticaEmprestimo`) para regras de prazo, limite simultâneo e multa diária por perfil de
  leitor, parametrizadas via `application.yml`.
- Validação de requisições com Jakarta Bean Validation e tratamento global de exceções padronizado conforme a **RFC
  9457** (`ProblemDetail`).
- Carga inicial automática em memória (`CargaInicialConfig`), coleção de testes (`biblioteca.postman_collection.json`) e
  documentação no `README.md`.

---

## Colaboradores

- [Pedro Henrique Loriato](https://github.com/PedroLoriato)