package pedro.biblioteca.policy;

import pedro.biblioteca.entity.enums.TipoLeitor;

import java.math.BigDecimal;
import java.time.Instant;

public interface PoliticaEmprestimo {

    TipoLeitor tipo();

    Integer prazoEmDias();

    Integer limiteEmprestimos();

    Instant calcularDataPrevistaDevolucao(Instant dataEmprestimo);

    BigDecimal calcularMulta(Instant dataPrevistaDevolucao, Instant dataDevolucao);
}