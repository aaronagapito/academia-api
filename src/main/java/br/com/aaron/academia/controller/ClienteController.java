package br.com.aaron.academia.controller;

import br.com.aaron.academia.dto.ClienteRequest;
import br.com.aaron.academia.dto.ClienteResponse;
import br.com.aaron.academia.service.ClienteService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endereços (endpoints) da API para os clientes.
 *
 * GET    /clientes       -> lista os clientes ativos
 * GET    /clientes/{id}  -> busca um cliente
 * POST   /clientes       -> cadastra
 * PUT    /clientes/{id}  -> altera
 * DELETE /clientes/{id}  -> desativa
 */
@Tag(name = "Clientes", description = "Cadastro e consulta de clientes da academia")
@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @Operation(summary = "Lista os clientes ativos, em ordem alfabética")
    @GetMapping
    public List<ClienteResponse> listar() {
        return service.listarAtivos();
    }

    @Operation(summary = "Busca um cliente pelo id")
    @GetMapping("/{id}")
    public ClienteResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @Operation(summary = "Cadastra um cliente")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // responde 201 (criado)
    public ClienteResponse cadastrar(@RequestBody @Valid ClienteRequest dados) {
        return service.cadastrar(dados);
    }

    @Operation(summary = "Altera os dados de um cliente")
    @PutMapping("/{id}")
    public ClienteResponse atualizar(@PathVariable Long id, @RequestBody @Valid ClienteRequest dados) {
        return service.atualizar(id, dados);
    }

    @Operation(summary = "Desativa um cliente (exclusão lógica)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // responde 204 (feito, sem conteúdo)
    public void desativar(@PathVariable Long id) {
        service.desativar(id);
    }
}
