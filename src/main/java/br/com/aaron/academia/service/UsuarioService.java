package br.com.aaron.academia.service;

import br.com.aaron.academia.dto.TrocaSenhaRequest;
import br.com.aaron.academia.dto.UsuarioRequest;
import br.com.aaron.academia.dto.UsuarioResponse;
import br.com.aaron.academia.exception.RecursoNaoEncontradoException;
import br.com.aaron.academia.exception.RegraDeNegocioException;
import br.com.aaron.academia.model.Usuario;
import br.com.aaron.academia.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Regras dos usuários do sistema.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder codificadorDeSenha;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder codificadorDeSenha) {
        this.repository = repository;
        this.codificadorDeSenha = codificadorDeSenha;
    }

    public UsuarioResponse meuPerfil(String login) {
        return UsuarioResponse.de(encontrarPorLogin(login));
    }

    public List<UsuarioResponse> listar() {
        List<UsuarioResponse> resposta = new ArrayList<>();
        for (Usuario usuario : repository.findAllByOrderByNomeAsc()) {
            resposta.add(UsuarioResponse.de(usuario));
        }
        return resposta;
    }

    @Transactional
    public UsuarioResponse cadastrar(UsuarioRequest dados) {
        if (repository.existsByLogin(dados.login())) {
            throw new RegraDeNegocioException("O login " + dados.login() + " já está em uso");
        }
        // A senha é transformada em hash antes de ir para o banco
        Usuario usuario = new Usuario(dados.nome(), dados.login(),
                codificadorDeSenha.encode(dados.senha()), dados.perfil());
        return UsuarioResponse.de(repository.save(usuario));
    }

    /**
     * Troca a senha do próprio usuário. Exige a senha atual, para que ninguém
     * consiga trocar a senha só por ter acesso a uma sessão aberta.
     */
    @Transactional
    public void trocarSenha(String login, TrocaSenhaRequest dados) {
        Usuario usuario = encontrarPorLogin(login);
        if (!codificadorDeSenha.matches(dados.senhaAtual(), usuario.getSenhaHash())) {
            throw new RegraDeNegocioException("A senha atual está incorreta");
        }
        usuario.setSenhaHash(codificadorDeSenha.encode(dados.novaSenha()));
        repository.save(usuario);
    }

    /**
     * Desativa um usuário (ele não consegue mais entrar).
     * O administrador não pode desativar a si mesmo, para não perder o acesso ao sistema.
     */
    @Transactional
    public void desativar(Long id, String loginDeQuemPediu) {
        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário " + id + " não encontrado"));
        if (usuario.getLogin().equals(loginDeQuemPediu)) {
            throw new RegraDeNegocioException("Você não pode desativar o seu próprio usuário");
        }
        usuario.setAtivo(false);
        repository.save(usuario);
    }

    private Usuario encontrarPorLogin(String login) {
        return repository.findByLogin(login)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário " + login + " não encontrado"));
    }
}
