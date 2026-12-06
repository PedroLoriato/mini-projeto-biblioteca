-- 1. Categorias
INSERT INTO categoria (nome, descricao)
VALUES ('Engenharia de Software',
        'Obras sobre arquitetura, boas práticas, refatoração e qualidade de código.'),
       ('Banco de Dados',
        'Livros sobre modelagem relacional, SQL, indexação e sistemas distribuídos.'),
       ('Sistemas Computacionais',
        'Publicações sobre sistemas operacionais, redes e fundamentos de computação.');

-- 2. Autores
INSERT INTO autor (nome, nacionalidade)
VALUES ('Robert C. Martin', 'Estados Unidos'),
       ('Martin Fowler', 'Reino Unido'),
       ('Kent Beck', 'Estados Unidos'),
       ('Martin Kleppmann', 'Alemanha'),
       ('Andrew S. Tanenbaum', 'Estados Unidos');

-- 3. Livros
INSERT INTO livro (titulo, isbn, ano_publicacao, quantidade_total, quantidade_disponivel, versao, categoria_id)
VALUES ('Código Limpo: Habilidades Práticas do Agile Software',
        '9788576082675',
        2009,
        4,
        3,
        0,
        (SELECT id FROM categoria WHERE nome = 'Engenharia de Software')),
       ('Arquitetura Limpa: O Guia do Artesão para Estrutura e Design de Software',
        '9788550804606',
        2019,
        3,
        3,
        0,
        (SELECT id FROM categoria WHERE nome = 'Engenharia de Software')),
       ('Refatoração: Aperfeiçoando o Design de Códigos Existentes',
        '9788575227244',
        2020,
        2,
        1,
        0,
        (SELECT id FROM categoria WHERE nome = 'Engenharia de Software')),
       ('Designing Data-Intensive Applications',
        '9781449373320',
        2017,
        3,
        3,
        0,
        (SELECT id FROM categoria WHERE nome = 'Banco de Dados')),
       ('Sistemas Operacionais Modernos',
        '9788543005676',
        2015,
        2,
        2,
        0,
        (SELECT id FROM categoria WHERE nome = 'Sistemas Computacionais')),
       ('Patterns of Enterprise Application Architecture',
        '9780321127426',
        2002,
        1,
        1,
        0,
        (SELECT id FROM categoria WHERE nome = 'Engenharia de Software'));

-- 4. Associação Livro <-> Autor
INSERT INTO livro_autor (livro_id, autor_id)
VALUES ((SELECT id FROM livro WHERE isbn = '9788576082675'),
        (SELECT id FROM autor WHERE nome = 'Robert C. Martin')),
       ((SELECT id FROM livro WHERE isbn = '9788550804606'),
        (SELECT id FROM autor WHERE nome = 'Robert C. Martin')),
       ((SELECT id FROM livro WHERE isbn = '9788575227244'),
        (SELECT id FROM autor WHERE nome = 'Martin Fowler')),
       ((SELECT id FROM livro WHERE isbn = '9788575227244'),
        (SELECT id FROM autor WHERE nome = 'Kent Beck')),
       ((SELECT id FROM livro WHERE isbn = '9781449373320'),
        (SELECT id FROM autor WHERE nome = 'Martin Kleppmann')),
       ((SELECT id FROM livro WHERE isbn = '9788543005676'),
        (SELECT id FROM autor WHERE nome = 'Andrew S. Tanenbaum')),
       ((SELECT id FROM livro WHERE isbn = '9780321127426'),
        (SELECT id FROM autor WHERE nome = 'Martin Fowler'));

-- 5. Leitores
INSERT INTO leitor (nome, email, tipo, logradouro, cidade, uf, cep)
VALUES ('Ana Clara Souza',
        'ana.souza@estudante.edu.br',
        'ALUNO',
        'Rua das Acácias, 120',
        'Santa Teresa',
        'ES',
        '29650000'),
       ('Lucas Mendes Oliveira',
        'lucas.oliveira@estudante.edu.br',
        'ALUNO',
        'Avenida José Ruschi, 450',
        'Santa Teresa',
        'ES',
        '29650000'),
       ('Prof. Carlos Eduardo Lima',
        'carlos.lima@docente.edu.br',
        'PROFESSOR',
        'Rua Coronel Bonfim, 88',
        'Vitória',
        'ES',
        '29010150'),
       ('Profa. Mariana Costa Ribeiro',
        'mariana.ribeiro@docente.edu.br',
        'PROFESSOR',
        'Rua São Lourenço, 310',
        'Santa Teresa',
        'ES',
        '29650000');

-- 6. Empréstimos
INSERT INTO emprestimo (data_emprestimo, data_prevista_devolucao, data_devolucao, multa, status, livro_id, leitor_id)
VALUES
    -- Cenário 1: Empréstimo ATIVO e ATRASADO (Aluno - prazo de 7 dias vencido há 13 dias)
    (CURRENT_TIMESTAMP - INTERVAL '20' DAY,
     CURRENT_TIMESTAMP - INTERVAL '13' DAY,
     NULL,
     0.00,
     'ATIVO',
     (SELECT id FROM livro WHERE isbn = '9788576082675'),
     (SELECT id FROM leitor WHERE email = 'ana.souza@estudante.edu.br')),

    -- Cenário 2: Empréstimo DEVOLVIDO com MULTA (Aluno - 5 dias de atraso x R$ 2,00 = R$ 10,00)
    (CURRENT_TIMESTAMP - INTERVAL '15' DAY,
     CURRENT_TIMESTAMP - INTERVAL '8' DAY,
     CURRENT_TIMESTAMP - INTERVAL '3' DAY,
     10.00,
     'DEVOLVIDO',
     (SELECT id FROM livro WHERE isbn = '9781449373320'),
     (SELECT id FROM leitor WHERE email = 'lucas.oliveira@estudante.edu.br')),

    -- Cenário 3: Empréstimo ATIVO e DENTRO DO PRAZO (Professor - prazo de 15 dias)
    (CURRENT_TIMESTAMP - INTERVAL '3' DAY,
     CURRENT_TIMESTAMP + INTERVAL '12' DAY,
     NULL,
     0.00,
     'ATIVO',
     (SELECT id FROM livro WHERE isbn = '9788575227244'),
     (SELECT id FROM leitor WHERE email = 'carlos.lima@docente.edu.br'));