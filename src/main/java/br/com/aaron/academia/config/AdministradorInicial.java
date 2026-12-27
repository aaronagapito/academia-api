package br.com.aaron.academia.config;

import br.com.aaron.academia.model.Perfil;
import br.com.aaron.academia.model.Usuario;
import br.com.aaron.academia.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Em produção (perfil "prod", sem os dados de demonstração), garante que exista
 * um administrador para o primeiro acesso.
 *
 * A senha vem da variável de ambiente ACADEMIA_ADMIN_SENHA e nunca fica no código.
 * Se a variável não for informada, a aplicação não inicia.
 */
@Component
@Profile("prod & !demo")
public class AdministradorInicial implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder codificadorDeSenha;
    private final String senhaDoAdministrador;

    public AdministradorInicial(UsuarioRepository usuarioRepository,
                                PasswordEncoder codificadorDeSenha,
                                @Value("${ACADEMIA_ADMIN_SENHA}") String senhaDoAdministrador) {
        this.usuarioRepository = usuarioRepository;
        this.codificadorDeSenha = codificadorDeSenha;
        this.senhaDoAdministrador = senhaDoAdministrador;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            usuarioRepository.save(new Usuario("Administrador", "admin",
                    codificadorDeSenha.encode(senhaDoAdministrador), Perfil.ADMINISTRADOR));
        }
    }
}
