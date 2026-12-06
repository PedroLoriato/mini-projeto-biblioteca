package pedro.biblioteca.specification;

import org.springframework.data.jpa.domain.Specification;
import pedro.biblioteca.entity.Emprestimo;
import pedro.biblioteca.entity.enums.StatusEmprestimo;

import java.util.Objects;

public final class EmprestimoSpecs {

    private EmprestimoSpecs() {
    }

    public static Specification<Emprestimo> leitorIgual(Long leitorId) {
        return (root, query, cb) -> Objects.isNull(leitorId)
                ? null
                : cb.equal(root.get("leitor").get("id"), leitorId);
    }

    public static Specification<Emprestimo> statusIgual(StatusEmprestimo status) {
        return (root, query, cb) -> Objects.isNull(status)
                ? null
                : cb.equal(root.get("status"), status);
    }
}