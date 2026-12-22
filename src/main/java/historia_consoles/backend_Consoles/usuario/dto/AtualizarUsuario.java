package historia_consoles.backend_Consoles.usuario.dto;

import historia_consoles.backend_Consoles.usuario.Role;
import historia_consoles.backend_Consoles.usuario.Usuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AtualizarUsuario(
        @NotBlank(message = "O login é obrigatório")
        @Size(min = 3, max = 100, message = "O login deve ter entre 3 e 100 caracteres")
        String login,
        @Size(min = 8, max = 200, message = "A senha deve ter entre 8 e 200 caracteres")
        String senha,
        Role role,
        Boolean ativo
) {
    public AtualizarUsuario(Usuario usuario) {
        this(
                usuario.getLogin(),
                usuario.getSenha(),
                usuario.getRole(),
                usuario.isAtivo()
        );
    }
}
