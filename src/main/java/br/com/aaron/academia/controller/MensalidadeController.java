package br.com.aaron.academia.controller;

import br.com.aaron.academia.dto.ClienteResponse;
import br.com.aaron.academia.dto.LancamentoResponse;
import br.com.aaron.academia.dto.MensalidadeRequest;
import br.com.aaron.academia.service.LancamentoService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;

/**
 * POST /mensalidades                        -> registra o pagamento da mensalidade
 * GET  /mensalidades/pendentes?mes=2026-12  -> clientes mensais que ainda não pagaram
 */
@Tag(name = "Mensalidades", description = "Pagamento de mensalidades do plano mensal")
@RestController
@RequestMapping("/mensalidades")
public class MensalidadeController {

    private final LancamentoService service;

    public MensalidadeController(LancamentoService service) {
        this.service = service;
    }

    @Operation(summary = "Registra o pagamento de uma mensalidade")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LancamentoResponse pagar(@RequestBody @Valid MensalidadeRequest dados) {
        return service.pagarMensalidade(dados);
    }

    @Operation(summary = "Lista os clientes mensais que não pagaram o mês")
    @GetMapping("/pendentes")
    public List<ClienteResponse> pendentes(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
        if (mes == null) {
            mes = YearMonth.now();
        }
        return service.listarMensalidadesPendentes(mes);
    }
}
