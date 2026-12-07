package pedro.biblioteca.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import pedro.biblioteca.entity.embeddable.Endereco;
import pedro.biblioteca.entity.enums.TipoLeitor;

import java.time.Instant;

@Entity
@Table(name = "leitor")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class Leitor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 9)
    private TipoLeitor tipo;

    @Embedded
    private Endereco endereco;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Builder.Default
    @Column(nullable = false)
    private Boolean ativo = Boolean.TRUE;

    public Boolean isAtivo() {
        return Boolean.TRUE.equals(this.ativo);
    }

    public void ativar() {
        this.ativo = Boolean.TRUE;
    }

    public void inativar() {
        this.ativo = Boolean.FALSE;
    }
}