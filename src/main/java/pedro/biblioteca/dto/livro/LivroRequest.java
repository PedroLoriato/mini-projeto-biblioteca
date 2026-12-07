package pedro.biblioteca.dto.livro;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record LivroRequest(
        @NotBlank(message = "O título é obrigatório")
        @Size(max = 200, message = "O título deve ter no máximo 200 caracteres")
        String titulo,

        @NotBlank(message = "O ISBN é obrigatório")
        @Pattern(regexp = "\\d{13}", message = "O ISBN deve conter exatamente 13 dígitos numéricos")
        String isbn,

        @NotNull(message = "O ano de publicação é obrigatório")
        @Min(value = 1450, message = "O ano de publicação deve ser a partir de 1450")
        Integer anoPublicacao,

        @NotNull(message = "A quantidade total é obrigatória")
        @Positive(message = "A quantidade total deve ser maior que zero")
        Integer quantidadeTotal,

        @NotNull(message = "O ID da categoria é obrigatório")
        @Positive(message = "O ID da categoria deve ser maior que zero")
        Long categoriaId,

        @NotEmpty(message = "O livro deve possuir ao menos um autor")
        List<@NotNull(message = "O ID do autor não pode ser nulo")
        @Positive(message = "O ID do autor deve ser maior que zero") Long> autoresIds
) {
}
