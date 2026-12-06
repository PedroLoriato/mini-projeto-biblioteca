package pedro.biblioteca.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Validated
@ConfigurationProperties(prefix = "biblioteca.emprestimo")
public record BibliotecaProperties(
        @NotNull @Valid PrazoDias prazoDias,
        @NotNull @Valid LimiteAtivos limiteAtivos,
        @NotNull @Valid MultaDiaria multaDiaria
) {
    public record PrazoDias(
            @Positive Integer aluno,
            @Positive Integer professor
    ) {
    }

    public record LimiteAtivos(
            @Positive Integer aluno,
            @Positive Integer professor
    ) {
    }

    public record MultaDiaria(
            @NotNull @Positive BigDecimal aluno,
            @NotNull @Positive BigDecimal professor
    ) {
    }
}