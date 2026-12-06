package pedro.biblioteca.policy;

import org.springframework.stereotype.Component;
import pedro.biblioteca.config.BibliotecaProperties;
import pedro.biblioteca.entity.enums.TipoLeitor;

@Component
public class PoliticaProfessor extends PoliticaEmprestimoBase {

    public PoliticaProfessor(BibliotecaProperties properties) {
        super(
                properties.prazoDias().professor(),
                properties.limiteAtivos().professor(),
                properties.multaDiaria().professor()
        );
    }

    @Override
    public TipoLeitor tipo() {
        return TipoLeitor.PROFESSOR;
    }
}