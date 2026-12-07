package pedro.biblioteca.specification;

import org.springframework.data.jpa.domain.Specification;
import pedro.biblioteca.entity.Leitor;
import pedro.biblioteca.entity.enums.TipoLeitor;
import pedro.biblioteca.util.TextoUtil;

import java.util.Objects;

public final class LeitorSpecs {

    private LeitorSpecs() {
    }

    public static Specification<Leitor> nomeContem(String nome) {
        return (root, query, cb) -> TextoUtil.contemTexto(nome)
                ? cb.like(cb.lower(root.get("nome")), TextoUtil.padraoLike(nome))
                : null;
    }

    public static Specification<Leitor> tipoIgual(TipoLeitor tipo) {
        return (root, query, cb) -> Objects.isNull(tipo)
                ? null
                : cb.equal(root.get("tipo"), tipo);
    }

    public static Specification<Leitor> ativoIgual(Boolean ativo) {
        return (root, query, cb) -> Objects.isNull(ativo)
                ? null
                : cb.equal(root.get("ativo"), ativo);
    }
}