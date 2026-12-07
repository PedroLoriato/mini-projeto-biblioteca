package pedro.biblioteca.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pedro.biblioteca.dto.categoria.CategoriaRequest;
import pedro.biblioteca.dto.categoria.CategoriaResponse;
import pedro.biblioteca.entity.Categoria;
import pedro.biblioteca.exception.ConflitoException;
import pedro.biblioteca.exception.RecursoNaoEncontradoException;
import pedro.biblioteca.mapper.CategoriaMapper;
import pedro.biblioteca.repository.CategoriaRepository;
import pedro.biblioteca.repository.LivroRepository;
import pedro.biblioteca.util.TextoUtil;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaService {

    private static final String RECURSO_CATEGORIA = "Categoria";
    private static final String MSG_NOME_DUPLICADO = "Já existe uma categoria cadastrada com o nome '%s'.";
    private static final String MSG_CATEGORIA_COM_LIVROS =
            "Não é possível remover a categoria %d pois possui livros vinculados.";

    private final CategoriaRepository repository;
    private final LivroRepository livroRepository;
    private final CategoriaMapper mapper;

    public Page<CategoriaResponse> listar(Pageable pageable) {
        return repository.findAll(pageable)
                .map(mapper::toResponse);
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest request) {
        validarNomeUnico(TextoUtil.normalizar(request.nome()));

        Categoria categoria = mapper.toEntity(request);
        Categoria categoriaSalva = repository.save(categoria);

        return mapper.toResponse(categoriaSalva);
    }

    @Transactional
    public void remover(Long id) {
        Categoria categoria = buscarEntidadePorId(id);
        validarCategoriaSemLivros(id);

        repository.delete(categoria);
    }

    private Categoria buscarEntidadePorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(RECURSO_CATEGORIA, id));
    }

    private void validarNomeUnico(String nome) {
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new ConflitoException(MSG_NOME_DUPLICADO.formatted(nome));
        }
    }

    private void validarCategoriaSemLivros(Long categoriaId) {
        if (livroRepository.existsByCategoriaId(categoriaId)) {
            throw new ConflitoException(MSG_CATEGORIA_COM_LIVROS.formatted(categoriaId));
        }
    }
}
