package pedro.biblioteca.dto.emprestimo;

import pedro.biblioteca.entity.enums.StatusEmprestimo;

import java.math.BigDecimal;
import java.time.Instant;

public record EmprestimoResponse(
        Long id,
        Long livroId,
        String titulo,
        Long leitorId,
        String leitor,
        Instant dataEmprestimo,
        Instant dataPrevistaDevolucao,
        Instant dataDevolucao,
        BigDecimal multa,
        StatusEmprestimo status,
        Boolean atrasado
) {
}
