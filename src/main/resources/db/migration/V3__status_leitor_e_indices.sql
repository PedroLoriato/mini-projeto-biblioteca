-- 1. Evolução de esquema: permite inativar/suspender leitores sem perder histórico
ALTER TABLE leitor
    ADD COLUMN ativo BOOLEAN NOT NULL DEFAULT TRUE;

-- 2. Índices para EmprestimoRepository e EmprestimoSpecs
-- Otimiza countByLeitorIdAndStatus, existeAtrasoParaLeitor e filtros por leitor/status
CREATE INDEX idx_emprestimo_leitor_status_prevista
    ON emprestimo (leitor_id, status, data_prevista_devolucao);

-- Otimiza buscarAtrasados (listagem global de atrasos) e filtro por status
CREATE INDEX idx_emprestimo_status_prevista
    ON emprestimo (status, data_prevista_devolucao);

-- Otimiza o ranking buscarMaisEmprestados (JOIN + GROUP BY livro_id) e validação de exclusão de livro
CREATE INDEX idx_emprestimo_livro_id
    ON emprestimo (livro_id);

-- 3. Índices para LivroRepository e LivroSpecs
-- Otimiza filtro por categoria e verificação de livros vinculados antes de excluir categoria
CREATE INDEX idx_livro_categoria_id
    ON livro (categoria_id);

-- Otimiza filtro de exemplares disponíveis (quantidade_disponivel > 0)
CREATE INDEX idx_livro_quantidade_disponivel
    ON livro (quantidade_disponivel);

-- Otimiza ordenação (?sort=titulo,asc)
CREATE INDEX idx_livro_titulo
    ON livro (titulo);

-- 4. Índice reverso para associação N:N (livro_autor)
-- A uk_livro_autor já indexa (livro_id, autor_id); este índice otimiza buscas partindo do autor
CREATE INDEX idx_livro_autor_autor_id
    ON livro_autor (autor_id);

-- 5. Índices para LeitorRepository, LeitorSpecs e AutorRepository
CREATE INDEX idx_leitor_ativo_tipo
    ON leitor (ativo, tipo);

CREATE INDEX idx_leitor_nome
    ON leitor (nome);

CREATE INDEX idx_autor_nome
    ON autor (nome);