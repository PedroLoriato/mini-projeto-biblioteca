package pedro.biblioteca.dto.relatorio;

public record LivroRanking(
        Long livroId,
        String titulo,
        Long totalEmprestimos
) {
}