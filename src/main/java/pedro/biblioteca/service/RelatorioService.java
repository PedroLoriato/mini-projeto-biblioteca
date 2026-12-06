package pedro.biblioteca.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pedro.biblioteca.dto.relatorio.LivroRanking;
import pedro.biblioteca.repository.EmprestimoRepository;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RelatorioService {

    private static final Integer PRIMEIRA_PAGINA = 0;
    private static final Integer LIMITE_MINIMO = 1;
    private static final Integer LIMITE_PADRAO = 5;
    private static final Integer LIMITE_MAXIMO = 100;

    private final EmprestimoRepository emprestimoRepository;

    public List<LivroRanking> listarMaisEmprestados(Integer limite) {
        int valorBase = Objects.isNull(limite) ? LIMITE_PADRAO : limite;
        int limiteAjustado = Math.clamp(valorBase, LIMITE_MINIMO, LIMITE_MAXIMO);

        return emprestimoRepository.buscarMaisEmprestados(
                PageRequest.of(PRIMEIRA_PAGINA, limiteAjustado)
        );
    }
}