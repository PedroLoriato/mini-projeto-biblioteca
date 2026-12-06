package pedro.biblioteca.dto.leitor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pedro.biblioteca.domain.enums.TipoLeitor;
import pedro.biblioteca.dto.endereco.EnderecoDTO;

public record LeitorRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "O e-mail deve ter um formato válido")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
        String email,

        @NotNull(message = "O tipo de leitor é obrigatório (ALUNO ou PROFESSOR)")
        TipoLeitor tipo,

        @NotNull(message = "O endereço é obrigatório")
        @Valid
        EnderecoDTO endereco
) {
}