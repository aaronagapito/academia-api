package br.com.aaron.academia.controller;

import br.com.aaron.academia.dto.AulaRequest;
import br.com.aaron.academia.dto.AulaResponse;
import br.com.aaron.academia.service.AulaService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * GET    /aulas                          -> grade dos próximos 7 dias
 * GET    /aulas?data=2026-12-20          -> aulas de um dia
 * GET    /aulas?salaId=4                 -> aulas de uma sala
 * GET    /aulas/{id}                     -> busca uma aula
 * POST   /aulas                          -> marca uma aula
 * PUT    /aulas/{id}                     -> altera uma aula
 * DELETE /aulas/{id}                     -> cancela uma aula
 */
@RestController
@RequestMapping("/aulas")
public class AulaController {

    private final AulaService service;

    public AulaController(AulaService service) {
        this.service = service;
    }

    @GetMapping
    public List<AulaResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @RequestParam(required = false) Long salaId) {
        return service.listar(data, salaId);
    }

    @GetMapping("/{id}")
    public AulaResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AulaResponse cadastrar(@RequestBody @Valid AulaRequest dados) {
        return service.cadastrar(dados);
    }

    @PutMapping("/{id}")
    public AulaResponse atualizar(@PathVariable Long id, @RequestBody @Valid AulaRequest dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@PathVariable Long id) {
        service.cancelar(id);
    }
}
