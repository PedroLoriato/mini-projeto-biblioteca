package pedro.biblioteca.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class MoedaUtil {

    private static final Integer ESCALA_PADRAO = 2;

    private MoedaUtil() {
    }

    public static BigDecimal zero() {
        return BigDecimal.ZERO.setScale(ESCALA_PADRAO, RoundingMode.HALF_UP);
    }

    public static BigDecimal arredondar(BigDecimal valor) {
        Objects.requireNonNull(valor, "O valor monetário é obrigatório");
        return valor.setScale(ESCALA_PADRAO, RoundingMode.HALF_UP);
    }
}
