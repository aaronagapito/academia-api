package br.com.aaron.academia.controller;

import br.com.aaron.academia.dto.BalancoResponse;
import br.com.aaron.academia.service.BalancoService;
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
@RestController
@RequestMapping("/balanco")
public class BalancoController {

    private final BalancoService service;

    public BalancoController(BalancoService service) {
        this.service = service;
    }

    @GetMapping
    public BalancoResponse gerar(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
        if (mes == null) {
            mes = YearMonth.now();
        }
        return service.gerar(mes);
    }
}
