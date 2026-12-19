package br.com.aaron.academia.controller;

import br.com.aaron.academia.dto.BalancoResponse;
import br.com.aaron.academia.service.BalancoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

/**
 * GET /balanco              -> balanço do mês atual
 * GET /balanco?mes=2026-12  -> balanço de um mês
 */
@Tag(name = "Balanço", description = "Balanço financeiro mensal")
@RestController
@RequestMapping("/balanco")
public class BalancoController {

    private final BalancoService service;

    public BalancoController(BalancoService service) {
        this.service = service;
    }

    @Operation(summary = "Gera o balanço financeiro de um mês")
    @GetMapping
    public BalancoResponse gerar(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
        if (mes == null) {
            mes = YearMonth.now();
        }
        return service.gerar(mes);
    }
}
