package pedro.biblioteca.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pedro.biblioteca.entity.enums.StatusEmprestimo;
import pedro.biblioteca.util.MoedaUtil;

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
    private BigDecimal multa = MoedaUtil.zero();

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
