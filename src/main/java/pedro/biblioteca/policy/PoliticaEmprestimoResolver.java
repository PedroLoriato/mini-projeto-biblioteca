package pedro.biblioteca.policy;

import org.springframework.stereotype.Component;
import pedro.biblioteca.entity.enums.TipoLeitor;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PoliticaEmprestimoResolver {

    private final Map<TipoLeitor, PoliticaEmprestimo> politicas;

    public PoliticaEmprestimoResolver(List<PoliticaEmprestimo> listaPoliticas) {
        this.politicas = listaPoliticas.stream()
                .collect(Collectors.toUnmodifiableMap(
                        PoliticaEmprestimo::tipo,
                        Function.identity()
                ));
    }

    public PoliticaEmprestimo resolver(TipoLeitor tipo) {
        return Optional.ofNullable(politicas.get(tipo))
                .orElseThrow(() -> new IllegalStateException("Nenhuma política configurada para o tipo: " + tipo));
    }
}