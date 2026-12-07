package pedro.biblioteca.specification;

import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;
import pedro.biblioteca.entity.Autor;
import pedro.biblioteca.entity.Livro;
import pedro.biblioteca.entity.LivroAutor;
import pedro.biblioteca.util.TextoUtil;

import java.util.Objects;

public final class LivroSpecs {

    private LivroSpecs() {
    }

    public static Specification<Livro> tituloContem(String titulo) {
        return (root, query, cb) -> TextoUtil.contemTexto(titulo)
                ? cb.like(cb.lower(root.get("titulo")), TextoUtil.padraoLike(titulo))
                : null;
    }

    public static Specification<Livro> autorContem(String nomeAutor) {
        return (root, query, cb) -> {
            if (!TextoUtil.contemTexto(nomeAutor)) {
                return null;
            }

            query.distinct(true);

            Join<Livro, LivroAutor> livroAutorJoin = root.join("autores");
            Join<LivroAutor, Autor> autorJoin = livroAutorJoin.join("autor");
            return cb.like(cb.lower(autorJoin.get("nome")), TextoUtil.padraoLike(nomeAutor));
        };
    }

    public static Specification<Livro> categoriaIgual(Long categoriaId) {
        return (root, query, cb) -> Objects.isNull(categoriaId)
                ? null
                : cb.equal(root.get("categoria").get("id"), categoriaId);
    }

    public static Specification<Livro> disponivel(Boolean disponivel) {
        return (root, query, cb) -> {
            if (Objects.isNull(disponivel)) {
                return null;
            }
            return disponivel
                    ? cb.greaterThan(root.get("quantidadeDisponivel"), Livro.ESTOQUE_ZERADO)
                    : cb.equal(root.get("quantidadeDisponivel"), Livro.ESTOQUE_ZERADO);
        };
    }
}
