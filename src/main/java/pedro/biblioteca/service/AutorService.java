package pedro.biblioteca.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pedro.biblioteca.dto.autor.AutorRequest;
import pedro.biblioteca.dto.autor.AutorResponse;
import pedro.biblioteca.entity.Autor;
import pedro.biblioteca.mapper.AutorMapper;
import pedro.biblioteca.repository.AutorRepository;
import pedro.biblioteca.util.TextoUtil;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AutorService {

    private final AutorRepository repository;
    private final AutorMapper mapper;

    public Page<AutorResponse> listar(String nome, Pageable pageable) {
        Page<Autor> pagina = TextoUtil.contemTexto(nome)
                ? repository.findByNomeContainingIgnoreCase(nome.trim(), pageable)
                : repository.findAll(pageable);

        return pagina.map(mapper::toResponse);
    }

    @Transactional
    public AutorResponse criar(AutorRequest request) {
        Autor autor = mapper.toEntity(request);
        Autor autorSalvo = repository.save(autor);

        return mapper.toResponse(autorSalvo);
    }
}