package pedro.biblioteca.policy;

import pedro.biblioteca.util.MoedaUtil;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public abstract class PoliticaEmprestimoBase implements PoliticaEmprestimo {

    private static final Long DIAS_ATRASO_MINIMO = 1L;
    private static final Integer ESCALA_MONETARIA = 2;

    private final Integer prazoDias;
    private final Integer limiteAtivos;
    private final BigDecimal multaDiaria;

    protected PoliticaEmprestimoBase(Integer prazoDias, Integer limiteAtivos, BigDecimal multaDiaria) {
        this.prazoDias = prazoDias;
        this.limiteAtivos = limiteAtivos;
        this.multaDiaria = multaDiaria;
    }

    @Override
    public Integer prazoEmDias() {
        return prazoDias;
    }

    @Override
    public Integer limiteEmprestimos() {
        return limiteAtivos;
    }

    @Override
    public Instant calcularDataPrevistaDevolucao(Instant dataEmprestimo) {
        return dataEmprestimo.plus(prazoDias, ChronoUnit.DAYS);
    }

    @Override
    public BigDecimal calcularMulta(Instant dataPrevistaDevolucao, Instant dataDevolucao) {
        if (!dataDevolucao.isAfter(dataPrevistaDevolucao)) {
            return MoedaUtil.zero();
        }

        Long diasCompletos = ChronoUnit.DAYS.between(dataPrevistaDevolucao, dataDevolucao);
        Long diasCobrados = Math.max(DIAS_ATRASO_MINIMO, diasCompletos);
        BigDecimal valorBruto = multaDiaria.multiply(BigDecimal.valueOf(diasCobrados));

        return MoedaUtil.arredondar(valorBruto);
    }
}