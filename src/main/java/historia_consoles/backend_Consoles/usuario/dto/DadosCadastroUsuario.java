package historia_consoles.backend_Consoles.usuario.dto;

import historia_consoles.backend_Consoles.usuario.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DadosCadastroUsuario(
        @NotBlank(message = "O login é obrigatório")
        @Size(min = 3, max = 100, message = "O login deve ter entre 3 e 100 caracteres")
        String login,
        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 8, max = 200, message = "A senha deve ter entre 8 e 200 caracteres")
        String senha,
        @NotNull(message = "O perfil é obrigatório")
        Role role,
        boolean ativo
) {
}
