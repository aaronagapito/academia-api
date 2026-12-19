package br.com.aaron.academia.controller;

import br.com.aaron.academia.dto.CapacidadeRequest;
import br.com.aaron.academia.dto.SalaResponse;
import br.com.aaron.academia.service.SalaService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * GET   /salas                 -> lista as 4 salas
 * GET   /salas/{id}            -> busca uma sala
 * PATCH /salas/{id}/capacidade -> altera a capacidade da sala
 *
 * Não há POST nem DELETE: as salas da academia são fixas.
 */
@Tag(name = "Salas", description = "As quatro salas fixas da academia")
@RestController
@RequestMapping("/salas")
public class SalaController {

    private final SalaService service;

    public SalaController(SalaService service) {
        this.service = service;
    }

    @Operation(summary = "Lista as quatro salas")
    @GetMapping
    public List<SalaResponse> listar() {
        return service.listar();
    }

    @Operation(summary = "Busca uma sala pelo id")
    @GetMapping("/{id}")
    public SalaResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @Operation(summary = "Altera a capacidade de uma sala")
    @PatchMapping("/{id}/capacidade")
    public SalaResponse alterarCapacidade(@PathVariable Long id, @RequestBody @Valid CapacidadeRequest dados) {
        return service.alterarCapacidade(id, dados.capacidade());
    }
}
