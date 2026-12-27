package br.com.aaron.academia.controller;

import br.com.aaron.academia.dto.TrocaSenhaRequest;
import br.com.aaron.academia.dto.UsuarioRequest;
import br.com.aaron.academia.dto.UsuarioResponse;
import br.com.aaron.academia.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

/**
 * GET    /usuarios/me        -> dados do usuário logado (qualquer perfil)
 * PATCH  /usuarios/me/senha  -> troca a própria senha (qualquer perfil)
 * GET    /usuarios           -> lista os usuários (administrador)
 * POST   /usuarios           -> cadastra um usuário (administrador)
 * DELETE /usuarios/{id}      -> desativa um usuário (administrador)
 *
 * O "Principal" é o usuário que fez a requisição, entregue pelo Spring Security.
 */
@Tag(name = "Usuários", description = "Usuários do sistema e perfis de acesso")
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @Operation(summary = "Mostra os dados do usuário logado")
    @GetMapping("/me")
    public UsuarioResponse meuPerfil(Principal usuarioLogado) {
        return service.meuPerfil(usuarioLogado.getName());
    }

    @Operation(summary = "Troca a senha do usuário logado")
    @PatchMapping("/me/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void trocarSenha(Principal usuarioLogado, @RequestBody @Valid TrocaSenhaRequest dados) {
        service.trocarSenha(usuarioLogado.getName(), dados);
    }

    @Operation(summary = "Lista os usuários do sistema (administrador)")
    @GetMapping
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @Operation(summary = "Cadastra um usuário (administrador)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse cadastrar(@RequestBody @Valid UsuarioRequest dados) {
        return service.cadastrar(dados);
    }

    @Operation(summary = "Desativa um usuário (administrador)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativar(@PathVariable Long id, Principal usuarioLogado) {
        service.desativar(id, usuarioLogado.getName());
    }
}
