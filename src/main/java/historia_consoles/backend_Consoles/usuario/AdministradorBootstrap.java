package historia_consoles.backend_Consoles.usuario;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class AdministradorBootstrap implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap-admin.login:}")
    private String login;

    @Value("${app.bootstrap-admin.password:}")
    private String password;

    @Override
    @Transactional
    public void run(String... args) {
        if (login.isBlank() || password.isBlank()) {
            return;
        }
        if (login.length() < 3 || password.length() < 8) {
            throw new IllegalStateException(
                    "BOOTSTRAP_ADMIN_LOGIN deve ter ao menos 3 caracteres e BOOTSTRAP_ADMIN_PASSWORD ao menos 8");
        }

        if (usuarioRepository.findByLogin(login) == null) {
            usuarioRepository.save(Usuario.builder()
                    .login(login)
                    .senha(passwordEncoder.encode(password))
                    .role(Role.ADMIN)
                    .ativo(true)
                    .build());
        }
    }
}
