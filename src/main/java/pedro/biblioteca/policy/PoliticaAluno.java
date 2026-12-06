package pedro.biblioteca.policy;

import org.springframework.stereotype.Component;
import pedro.biblioteca.config.BibliotecaProperties;
import pedro.biblioteca.entity.enums.TipoLeitor;


@Component
public class PoliticaAluno extends PoliticaEmprestimoBase {

    public PoliticaAluno(BibliotecaProperties properties) {
        super(
                properties.prazoDias().aluno(),
                properties.limiteAtivos().aluno(),
                properties.multaDiaria().aluno()
        );
    }

    @Override
    public TipoLeitor tipo() {
        return TipoLeitor.ALUNO;
    }
}