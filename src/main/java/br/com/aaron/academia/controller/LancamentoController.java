package br.com.aaron.academia.controller;

import br.com.aaron.academia.dto.LancamentoRequest;
import br.com.aaron.academia.dto.LancamentoResponse;
import br.com.aaron.academia.model.TipoLancamento;
import br.com.aaron.academia.service.LancamentoService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;

/**
 * GET    /lancamentos                         -> lançamentos do mês atual
 * GET    /lancamentos?mes=2026-12&tipo=DESPESA -> filtra por mês e tipo
 * POST   /lancamentos                         -> registra despesa ou outra receita
 * DELETE /lancamentos/{id}                    -> exclui lançamento do mês atual
 */
@Tag(name = "Lançamentos", description = "Despesas e outras receitas")
@RestController
@RequestMapping("/lancamentos")
public class LancamentoController {

    private final LancamentoService service;

    public LancamentoController(LancamentoService service) {
        this.service = service;
    }

    @Operation(summary = "Lista os lançamentos de um mês")
    @GetMapping
    public List<LancamentoResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes,
            @RequestParam(required = false) TipoLancamento tipo) {
        if (mes == null) {
            mes = YearMonth.now();
        }
        return service.listar(mes, tipo);
    }

    @Operation(summary = "Registra uma despesa ou outra receita")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LancamentoResponse lancar(@RequestBody @Valid LancamentoRequest dados) {
        return service.lancar(dados);
    }

    @Operation(summary = "Exclui um lançamento do mês atual")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
