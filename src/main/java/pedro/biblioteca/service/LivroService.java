package pedro.biblioteca.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pedro.biblioteca.dto.livro.LivroRequest;
import pedro.biblioteca.dto.livro.LivroResponse;
import pedro.biblioteca.entity.Autor;
import pedro.biblioteca.entity.Categoria;
import pedro.biblioteca.entity.Livro;
import pedro.biblioteca.entity.enums.StatusEmprestimo;
import pedro.biblioteca.exception.ConflitoException;
import pedro.biblioteca.exception.RecursoNaoEncontradoException;
import pedro.biblioteca.mapper.LivroMapper;
import pedro.biblioteca.repository.AutorRepository;
import pedro.biblioteca.repository.CategoriaRepository;
import pedro.biblioteca.repository.EmprestimoRepository;
import pedro.biblioteca.repository.LivroRepository;
import pedro.biblioteca.specification.LivroSpecs;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LivroService {

    private static final String RECURSO_LIVRO = "Livro";
    private static final String RECURSO_CATEGORIA = "Categoria";
    private static final String RECURSO_AUTOR = "Autor";

    private static final String MSG_ISBN_DUPLICADO = "Já existe um livro cadastrado com o ISBN %s";
    private static final String MSG_QUANTIDADE_TOTAL_INVALIDA =
            "A quantidade total não pode ser menor que os %d exemplares atualmente emprestados.";
    private static final String MSG_LIVRO_COM_EMPRESTIMOS_ATIVOS =
            "Não é possível remover o livro %d pois possui empréstimos ativos.";

    private final LivroRepository repository;
    private final CategoriaRepository categoriaRepository;
    private final AutorRepository autorRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final LivroMapper mapper;

    public Page<LivroResponse> listar(
            String titulo,
            String autor,
            Long categoriaId,
            Boolean disponivel,
            Pageable pageable
    ) {
        Specification<Livro> filtro = Specification.allOf(
                LivroSpecs.tituloContem(titulo),
                LivroSpecs.autorContem(autor),
                LivroSpecs.categoriaIgual(categoriaId),
                LivroSpecs.apenasDisponiveis(disponivel)
        );

        return repository.findAll(filtro, pageable)
                .map(mapper::toResponse);
    }

    public LivroResponse buscarPorId(Long id) {
        return mapper.toResponse(buscarComDetalhesPorId(id));
    }

    @Transactional
    public LivroResponse criar(LivroRequest request) {
        validarIsbnDisponivel(request.isbn());

        Livro novoLivro = montarNovoLivro(request);
        Livro livroSalvo = repository.save(novoLivro);

        return mapper.toResponse(livroSalvo);
    }

    @Transactional
    public LivroResponse atualizar(Long id, LivroRequest request) {
        Livro livro = buscarComDetalhesPorId(id);
        int emprestados = contarEmprestimosAtivos(id);

        validarAtualizacao(livro, request, emprestados);
        aplicarAtualizacao(livro, request, emprestados);

        return mapper.toResponse(livro);
    }

    @Transactional
    public void remover(Long id) {
        Livro livro = buscarEntidadePorId(id);
        validarSemEmprestimosAtivos(id);

        repository.delete(livro);
    }

    private Livro montarNovoLivro(LivroRequest request) {
        Livro livro = mapper.toEntity(request);
        associarRelacionamentos(livro, request);
        return livro;
    }

    private void aplicarAtualizacao(Livro livro, LivroRequest request, Integer emprestados) {
        mapper.updateEntity(request, livro);
        associarRelacionamentos(livro, request);
        livro.recalcularDisponibilidade(request.quantidadeTotal(), emprestados);
    }

    private void associarRelacionamentos(Livro livro, LivroRequest request) {
        Categoria categoria = buscarCategoriaPorId(request.categoriaId());
        List<Autor> autores = buscarAutoresPorIds(request.autoresIds());
        livro.vincularCategoriaEAutores(categoria, autores);
    }

    private Livro buscarEntidadePorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(RECURSO_LIVRO, id));
    }

    private Livro buscarComDetalhesPorId(Long id) {
        return repository.findComDetalhesById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(RECURSO_LIVRO, id));
    }

    private Categoria buscarCategoriaPorId(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(RECURSO_CATEGORIA, categoriaId));
    }

    private List<Autor> buscarAutoresPorIds(List<Long> autoresIds) {
        Set<Long> idsUnicos = new LinkedHashSet<>(autoresIds);
        Map<Long, Autor> autoresPorId = autorRepository.findAllById(idsUnicos).stream()
                .collect(Collectors.toMap(Autor::getId, Function.identity()));

        return idsUnicos.stream()
                .map(id -> Optional.ofNullable(autoresPorId.get(id))
                        .orElseThrow(() -> new RecursoNaoEncontradoException(RECURSO_AUTOR, id)))
                .toList();
    }

    private Integer contarEmprestimosAtivos(Long livroId) {
        long ativos = emprestimoRepository.countByLivroIdAndStatus(livroId, StatusEmprestimo.ATIVO);
        return Math.toIntExact(ativos);
    }

    private void validarAtualizacao(Livro livro, LivroRequest request, Integer emprestados) {
        validarIsbnDisponivelParaAtualizacao(livro.getId(), livro.getIsbn(), request.isbn());
        validarQuantidadeTotalMinima(request.quantidadeTotal(), emprestados);
    }

    private void validarIsbnDisponivel(String isbn) {
        if (repository.existsByIsbn(isbn)) {
            throw new ConflitoException(MSG_ISBN_DUPLICADO.formatted(isbn));
        }
    }

    private void validarIsbnDisponivelParaAtualizacao(Long id, String isbnAtual, String novoIsbn) {
        if (repository.existsByIsbnAndIdNot(novoIsbn, id)) {
            throw new ConflitoException(MSG_ISBN_DUPLICADO.formatted(novoIsbn));
        }
    }

    private void validarQuantidadeTotalMinima(Integer novaQuantidadeTotal, Integer emprestados) {
        if (novaQuantidadeTotal < emprestados) {
            throw new ConflitoException(MSG_QUANTIDADE_TOTAL_INVALIDA.formatted(emprestados));
        }
    }

    private void validarSemEmprestimosAtivos(Long livroId) {
        if (emprestimoRepository.existsByLivroIdAndStatus(livroId, StatusEmprestimo.ATIVO)) {
            throw new ConflitoException(MSG_LIVRO_COM_EMPRESTIMOS_ATIVOS.formatted(livroId));
        }
    }
}