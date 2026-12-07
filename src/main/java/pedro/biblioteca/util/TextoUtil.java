package pedro.biblioteca.util;

import java.util.Objects;

public final class TextoUtil {

    private static final String CURINGA_LIKE = "%";

    private TextoUtil() {
    }

    public static Boolean contemTexto(String valor) {
        return Objects.nonNull(valor) && !valor.isBlank();
    }

    public static String normalizar(String valor) {
        return contemTexto(valor) ? valor.trim() : null;
    }

    public static String padraoLike(String valor) {
        return CURINGA_LIKE + valor.trim().toLowerCase() + CURINGA_LIKE;
    }
}
