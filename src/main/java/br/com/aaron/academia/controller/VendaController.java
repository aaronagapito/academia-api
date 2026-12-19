package br.com.aaron.academia.controller;

import br.com.aaron.academia.dto.VendaRequest;
import br.com.aaron.academia.dto.VendaResponse;
import br.com.aaron.academia.service.VendaService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * GET   /vendas                    -> lista as vendas (mais recentes primeiro)
 * GET   /vendas?data=2026-12-20    -> vendas de um dia
 * GET   /vendas/{id}               -> busca uma venda
 * POST  /vendas                    -> registra uma venda
 * PATCH /vendas/{id}/cancelar      -> cancela e devolve os produtos ao estoque
 */
@RestController
@RequestMapping("/vendas")
public class VendaController {

    private final VendaService service;

    public VendaController(VendaService service) {
        this.service = service;
    }

    @GetMapping
    public List<VendaResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return service.listar(data);
    }

    @GetMapping("/{id}")
    public VendaResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VendaResponse vender(@RequestBody @Valid VendaRequest dados) {
        return service.vender(dados);
    }

    @PatchMapping("/{id}/cancelar")
    public VendaResponse cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }
}
