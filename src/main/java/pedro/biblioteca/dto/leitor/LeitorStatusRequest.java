package pedro.biblioteca.dto.leitor;

import jakarta.validation.constraints.NotNull;

public record LeitorStatusRequest(
        @NotNull(message = "O campo 'ativo' é obrigatório.")
        Boolean ativo
) {
}