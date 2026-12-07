package pedro.biblioteca.util;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

public final class UriUtil {

    private static final String CAMINHO_ID = "/{id}";

    private UriUtil() {
    }

    public static URI criarLocation(Long id) {
        return ServletUriComponentsBuilder.fromCurrentRequest()
                .path(CAMINHO_ID)
                .buildAndExpand(id)
                .toUri();
    }
}
