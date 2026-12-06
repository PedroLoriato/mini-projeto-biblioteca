package pedro.biblioteca.dto.leitor;

import pedro.biblioteca.domain.enums.TipoLeitor;
import pedro.biblioteca.dto.endereco.EnderecoDTO;

import java.time.Instant;

public record LeitorResponse(
        Long id,
        String nome,
        String email,
        TipoLeitor tipo,
        EnderecoDTO endereco,
        Instant criadoEm
) {
}