package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.Perfil;
import br.com.aaron.academia.model.Usuario;

/**
 * Dados de um usuário devolvidos pela API. A senha (nem o hash) nunca aparece aqui.
 */
public record UsuarioResponse(
        Long id,
        String nome,
        String login,
        Perfil perfil,
        boolean ativo
) {

    public static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getLogin(),
                usuario.getPerfil(), usuario.isAtivo());
    }
}
