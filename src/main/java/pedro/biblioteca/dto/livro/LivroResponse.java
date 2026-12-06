package pedro.biblioteca.dto.livro;

import java.time.Instant;
import java.util.List;

public record LivroResponse(
        Long id,
        String titulo,
        String isbn,
        Integer anoPublicacao,
        String categoria,
        List<String> autores,
        Integer quantidadeTotal,
        Integer quantidadeDisponivel,
        Instant criadoEm
) {
}