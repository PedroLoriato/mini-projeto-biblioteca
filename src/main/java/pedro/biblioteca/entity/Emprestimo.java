package pedro.biblioteca.entity;

import jakarta.persistence.*;
import lombok.*;
import pedro.biblioteca.entity.enums.StatusEmprestimo;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "emprestimo")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class Emprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_emprestimo", nullable = false)
    private Instant dataEmprestimo;

    @Column(name = "data_prevista_devolucao", nullable = false)
    private Instant dataPrevistaDevolucao;

    @Column(name = "data_devolucao")
    private Instant dataDevolucao;

    @Builder.Default
    @Column(name = "multa", nullable = false, precision = 10, scale = 2)
    private BigDecimal multa = BigDecimal.ZERO;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 9)
    private StatusEmprestimo status = StatusEmprestimo.ATIVO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "leitor_id", nullable = false)
    private Leitor leitor;

    public Boolean isDevolvido() {
        return StatusEmprestimo.DEVOLVIDO.equals(this.status);
    }

    public Boolean isAtrasado() {
        return isAtrasado(Instant.now());
    }

    public Boolean isAtrasado(Instant referencia) {
        return StatusEmprestimo.ATIVO.equals(this.status)
                && Objects.nonNull(this.dataPrevistaDevolucao)
                && Objects.nonNull(referencia)
                && referencia.isAfter(this.dataPrevistaDevolucao);
    }

    public void devolverLivro(Instant dataDevolucao, BigDecimal multaCalculada) {
        this.dataDevolucao = dataDevolucao;
        this.multa = multaCalculada;
        this.status = StatusEmprestimo.DEVOLVIDO;
        this.livro.incrementarDisponibilidade();
    }
}