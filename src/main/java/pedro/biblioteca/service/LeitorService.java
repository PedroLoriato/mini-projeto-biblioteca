package pedro.biblioteca.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pedro.biblioteca.dto.leitor.LeitorRequest;
import pedro.biblioteca.dto.leitor.LeitorResponse;
import pedro.biblioteca.entity.Leitor;
import pedro.biblioteca.entity.enums.StatusEmprestimo;
import pedro.biblioteca.entity.enums.TipoLeitor;
import pedro.biblioteca.exception.ConflitoException;
import pedro.biblioteca.exception.RecursoNaoEncontradoException;
import pedro.biblioteca.mapper.LeitorMapper;
import pedro.biblioteca.repository.EmprestimoRepository;
import pedro.biblioteca.repository.LeitorRepository;
import pedro.biblioteca.specification.LeitorSpecs;
import pedro.biblioteca.util.TextoUtil;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeitorService {

    private static final String RECURSO_LEITOR = "Leitor";
    private static final String MSG_EMAIL_DUPLICADO = "Já existe um leitor cadastrado com o e-mail %s.";
    private static final String MSG_LEITOR_COM_EMPRESTIMOS_ATIVOS =
            "Não é possível remover o leitor %d pois possui empréstimos ativos.";

    private final LeitorRepository repository;
    private final EmprestimoRepository emprestimoRepository;
    private final LeitorMapper mapper;

    public Page<LeitorResponse> listar(String nome, TipoLeitor tipo, Boolean ativo, Pageable pageable) {
        Specification<Leitor> filtro = Specification.allOf(
                LeitorSpecs.nomeContem(nome),
                LeitorSpecs.tipoIgual(tipo),
                LeitorSpecs.ativoIgual(ativo)
        );

        return repository.findAll(filtro, pageable)
                .map(mapper::toResponse);
    }

    public LeitorResponse buscarPorId(Long id) {
        return mapper.toResponse(buscarEntidadePorId(id));
    }

    @Transactional
    public LeitorResponse criar(LeitorRequest request) {
        validarEmailUnico(TextoUtil.normalizar(request.email()));

        Leitor leitor = mapper.toEntity(request);
        Leitor leitorSalvo = repository.save(leitor);

        return mapper.toResponse(leitorSalvo);
    }

    @Transactional
    public LeitorResponse atualizar(Long id, LeitorRequest request) {
        Leitor leitor = buscarEntidadePorId(id);
        validarAtualizacaoEmail(id, TextoUtil.normalizar(request.email()));

        mapper.updateEntity(request, leitor);

        return mapper.toResponse(leitor);
    }

    @Transactional
    public void atualizarStatus(Long id, Boolean ativo) {
        Leitor leitor = buscarEntidadePorId(id);

        if (Boolean.TRUE.equals(ativo)) {
            leitor.ativar();
        } else {
            leitor.inativar();
        }
    }

    @Transactional
    public void remover(Long id) {
        Leitor leitor = buscarEntidadePorId(id);
        validarSemEmprestimosAtivos(id);

        repository.delete(leitor);
    }

    private Leitor buscarEntidadePorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(RECURSO_LEITOR, id));
    }

    private void validarEmailUnico(String email) {
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new ConflitoException(MSG_EMAIL_DUPLICADO.formatted(email));
        }
    }

    private void validarAtualizacaoEmail(Long id, String novoEmail) {
        if (repository.existsByEmailIgnoreCaseAndIdNot(novoEmail, id)) {
            throw new ConflitoException(MSG_EMAIL_DUPLICADO.formatted(novoEmail));
        }
    }

    private void validarSemEmprestimosAtivos(Long leitorId) {
        if (emprestimoRepository.existsByLeitorIdAndStatus(leitorId, StatusEmprestimo.ATIVO)) {
            throw new ConflitoException(MSG_LEITOR_COM_EMPRESTIMOS_ATIVOS.formatted(leitorId));
        }
    }
}
