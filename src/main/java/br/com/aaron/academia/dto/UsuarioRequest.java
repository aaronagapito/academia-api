package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.Perfil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Dados para o administrador cadastrar um novo usuário do sistema.
 */
public record UsuarioRequest(

        @NotBlank(message = "O nome é obrigatório")
        String nome,

        @NotBlank(message = "O login é obrigatório")
        @Pattern(regexp = "[a-z0-9._]{3,50}",
                message = "O login deve ter de 3 a 50 caracteres: letras minúsculas, números, ponto ou sublinhado")
        String login,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 6, max = 100, message = "A senha deve ter pelo menos 6 caracteres")
        String senha,

        @NotNull(message = "O perfil é obrigatório (FUNCIONARIO ou ADMINISTRADOR)")
        Perfil perfil
) {
}
