package pedro.biblioteca.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pedro.biblioteca.dto.relatorio.LivroRanking;
import pedro.biblioteca.repository.EmprestimoRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RelatorioService {

    private static final Integer PRIMEIRA_PAGINA = 0;

    private final EmprestimoRepository emprestimoRepository;

    public List<LivroRanking> buscarMaisEmprestados(Integer limite) {
        return emprestimoRepository.buscarMaisEmprestados(PageRequest.of(PRIMEIRA_PAGINA, limite));
    }
}