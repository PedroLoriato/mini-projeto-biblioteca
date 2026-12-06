package pedro.biblioteca.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "livro")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Livro {
    private static final Integer ESTOQUE_ZERADO = 0;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "isbn", nullable = false, unique = true, length = 13)
    private String isbn;

    @Column(name = "ano_publicacao", nullable = false)
    private Integer anoPublicacao;

    @Column(name = "quantidade_total", nullable = false)
    private Integer quantidadeTotal;

    @Column(name = "quantidade_disponivel", nullable = false)
    private Integer quantidadeDisponivel;

    @Version
    @Column(name = "versao", nullable = false)
    private Long versao;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @OneToMany(mappedBy = "livro", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LivroAutor> autores = new ArrayList<>();

    public void adicionarAutor(Autor autor) {
        this.autores.add(new LivroAutor(this, autor));
    }

    public void atualizarAutores(List<Autor> novosAutores) {
        Set<Long> novosIds = novosAutores.stream()
                .map(Autor::getId)
                .collect(Collectors.toSet());

        this.autores.removeIf(vinculo -> !novosIds.contains(vinculo.getAutor().getId()));

        Set<Long> idsAtuais = this.autores.stream()
                .map(vinculo -> vinculo.getAutor().getId())
                .collect(Collectors.toSet());

        novosAutores.stream()
                .filter(autor -> !idsAtuais.contains(autor.getId()))
                .forEach(this::adicionarAutor);
    }

    public Boolean contemExemplarDisponivel() {
        return Objects.nonNull(this.quantidadeDisponivel) && this.quantidadeDisponivel > ESTOQUE_ZERADO;
    }

    public void decrementarDisponibilidade() {
        this.quantidadeDisponivel--;
    }

    public void incrementarDisponibilidade() {
        this.quantidadeDisponivel++;
    }

    public void vincularCategoriaEAutores(Categoria categoria, List<Autor> novosAutores) {
        this.categoria = categoria;
        atualizarAutores(novosAutores);
    }

    public void recalcularDisponibilidade(Integer novaQuantidadeTotal, Integer quantidadeEmprestada) {
        this.quantidadeDisponivel = novaQuantidadeTotal - quantidadeEmprestada;
    }
}