package pedro.biblioteca.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pedro.biblioteca.domain.enums.StatusEmprestimo;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "emprestimo")
@Getter
@Setter
@NoArgsConstructor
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

    @Column(name = "multa", nullable = false, precision = 10, scale = 2)
    private BigDecimal multa = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusEmprestimo status = StatusEmprestimo.ATIVO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "leitor_id", nullable = false)
    private Leitor leitor;

    @Transient
    public boolean isAtrasado() {
        return this.status == StatusEmprestimo.ATIVO
                && this.dataPrevistaDevolucao != null
                && Instant.now().isAfter(this.dataPrevistaDevolucao);
    }
}