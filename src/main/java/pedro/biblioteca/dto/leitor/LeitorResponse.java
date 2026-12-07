package pedro.biblioteca.dto.leitor;

import pedro.biblioteca.dto.endereco.EnderecoDTO;
import pedro.biblioteca.entity.enums.TipoLeitor;

import java.time.Instant;

public record LeitorResponse(
        Long id,
        String nome,
        String email,
        TipoLeitor tipo,
        EnderecoDTO endereco,
        Instant criadoEm,
        Boolean ativo
) {
}