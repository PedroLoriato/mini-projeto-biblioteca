package pedro.biblioteca.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pedro.biblioteca.dto.emprestimo.EmprestimoRequest;
import pedro.biblioteca.dto.emprestimo.EmprestimoResponse;
import pedro.biblioteca.entity.Emprestimo;
import pedro.biblioteca.entity.Leitor;
import pedro.biblioteca.entity.Livro;
import pedro.biblioteca.entity.enums.StatusEmprestimo;
import pedro.biblioteca.exception.ConflitoException;
import pedro.biblioteca.exception.RecursoNaoEncontradoException;
import pedro.biblioteca.mapper.EmprestimoMapper;
import pedro.biblioteca.policy.PoliticaEmprestimo;
import pedro.biblioteca.policy.PoliticaEmprestimoResolver;
import pedro.biblioteca.repository.EmprestimoRepository;
import pedro.biblioteca.repository.LeitorRepository;
import pedro.biblioteca.repository.LivroRepository;
import pedro.biblioteca.specification.EmprestimoSpecs;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmprestimoService {

    private static final String RECURSO_EMPRESTIMO = "Empréstimo";
    private static final String RECURSO_LIVRO = "Livro";
    private static final String RECURSO_LEITOR = "Leitor";

    private static final String MSG_LIVRO_INDISPONIVEL =
            "O livro '%s' não possui exemplares disponíveis para empréstimo.";
    private static final String MSG_LEITOR_COM_ATRASO =
            "O leitor %s possui empréstimo em atraso e não pode realizar novos empréstimos.";
    private static final String MSG_LIMITE_EMPRESTIMOS_ATINGIDO =
            "O leitor atingiu o limite máximo de %d empréstimos ativos.";
    private static final String MSG_EMPRESTIMO_JA_DEVOLVIDO =
            "O empréstimo %d já foi devolvido.";
    private static final String MSG_LEITOR_INATIVO =
            "O leitor %s está inativo e não pode realizar empréstimos.";

    private final EmprestimoRepository repository;
    private final LivroRepository livroRepository;
    private final LeitorRepository leitorRepository;
    private final PoliticaEmprestimoResolver politicaResolver;
    private final EmprestimoMapper mapper;
    private final Clock clock;

    public Page<EmprestimoResponse> listar(Long leitorId, StatusEmprestimo status, Pageable pageable) {
        Specification<Emprestimo> filtro = Specification.allOf(
                EmprestimoSpecs.leitorIgual(leitorId),
                EmprestimoSpecs.statusIgual(status)
        );
        Instant referencia = agora();

        return repository.findAll(filtro, pageable)
                .map(emprestimo -> mapper.toResponse(emprestimo, referencia));
    }

    public Page<EmprestimoResponse> listarAtrasados(Pageable pageable) {
        Instant referencia = agora();

        return repository.buscarAtrasados(StatusEmprestimo.ATIVO, referencia, pageable)
                .map(emprestimo -> mapper.toResponse(emprestimo, referencia));
    }

    public EmprestimoResponse buscarPorId(Long id) {
        return mapper.toResponse(buscarComDetalhesPorId(id), agora());
    }

    @Transactional
    public EmprestimoResponse realizarEmprestimo(EmprestimoRequest request) {
        Livro livro = buscarLivroPorId(request.livroId());
        Leitor leitor = buscarLeitorPorId(request.leitorId());
        Instant dataEmprestimo = agora();
        PoliticaEmprestimo politica = politicaResolver.resolver(leitor.getTipo());

        validarRegrasEmprestimo(livro, leitor, dataEmprestimo, politica);

        Emprestimo emprestimoSalvo = registrarNovoEmprestimo(livro, leitor, dataEmprestimo, politica);
        return mapper.toResponse(emprestimoSalvo, dataEmprestimo);
    }

    @Transactional
    public EmprestimoResponse registrarDevolucao(Long id) {
        Emprestimo emprestimo = buscarComDetalhesPorId(id);
        validarEmprestimoAtivo(emprestimo);

        Instant dataDevolucao = agora();
        aplicarDevolucao(emprestimo, dataDevolucao);

        return mapper.toResponse(emprestimo, dataDevolucao);
    }

    private Instant agora() {
        return Instant.now(clock);
    }

    private void validarRegrasEmprestimo(
            Livro livro,
            Leitor leitor,
            Instant referencia,
            PoliticaEmprestimo politica
    ) {
        validarLeitorAtivo(leitor);
        validarDisponibilidadeLivro(livro);
        validarLeitorSemAtrasos(leitor, referencia);
        validarLimiteEmprestimosAtivos(leitor, politica);
    }

    private Emprestimo registrarNovoEmprestimo(
            Livro livro,
            Leitor leitor,
            Instant dataEmprestimo,
            PoliticaEmprestimo politica
    ) {
        livro.decrementarDisponibilidade();
        Emprestimo novoEmprestimo = construirEmprestimo(livro, leitor, dataEmprestimo, politica);
        return repository.save(novoEmprestimo);
    }

    private Emprestimo construirEmprestimo(
            Livro livro,
            Leitor leitor,
            Instant dataEmprestimo,
            PoliticaEmprestimo politica
    ) {
        return Emprestimo.builder()
                .livro(livro)
                .leitor(leitor)
                .dataEmprestimo(dataEmprestimo)
                .dataPrevistaDevolucao(politica.calcularDataPrevistaDevolucao(dataEmprestimo))
                .build();
    }

    private void aplicarDevolucao(Emprestimo emprestimo, Instant dataDevolucao) {
        PoliticaEmprestimo politica = politicaResolver.resolver(emprestimo.getLeitor().getTipo());
        BigDecimal multaCalculada = politica.calcularMulta(emprestimo.getDataPrevistaDevolucao(), dataDevolucao);

        emprestimo.devolverLivro(dataDevolucao, multaCalculada);
    }

    private Emprestimo buscarComDetalhesPorId(Long id) {
        return repository.findComDetalhesById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(RECURSO_EMPRESTIMO, id));
    }

    private Livro buscarLivroPorId(Long livroId) {
        return livroRepository.findById(livroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(RECURSO_LIVRO, livroId));
    }

    private Leitor buscarLeitorPorId(Long leitorId) {
        return leitorRepository.findById(leitorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(RECURSO_LEITOR, leitorId));
    }

    private void validarDisponibilidadeLivro(Livro livro) {
        if (!livro.contemExemplarDisponivel()) {
            throw new ConflitoException(MSG_LIVRO_INDISPONIVEL.formatted(livro.getTitulo()));
        }
    }

    private void validarLeitorAtivo(Leitor leitor) {
        if (!leitor.isAtivo()) {
            throw new ConflitoException(MSG_LEITOR_INATIVO.formatted(leitor.getNome()));
        }
    }

    private void validarLeitorSemAtrasos(Leitor leitor, Instant referencia) {
        if (repository.existeAtrasoParaLeitor(leitor.getId(), StatusEmprestimo.ATIVO, referencia)) {
            throw new ConflitoException(MSG_LEITOR_COM_ATRASO.formatted(leitor.getNome()));
        }
    }

    private void validarLimiteEmprestimosAtivos(Leitor leitor, PoliticaEmprestimo politica) {
        Long ativos = repository.countByLeitorIdAndStatus(leitor.getId(), StatusEmprestimo.ATIVO);
        Integer limite = politica.limiteEmprestimos();

        if (ativos >= limite) {
            throw new ConflitoException(MSG_LIMITE_EMPRESTIMOS_ATINGIDO.formatted(limite));
        }
    }

    private void validarEmprestimoAtivo(Emprestimo emprestimo) {
        if (emprestimo.isDevolvido()) {
            throw new ConflitoException(MSG_EMPRESTIMO_JA_DEVOLVIDO.formatted(emprestimo.getId()));
        }
    }
}
