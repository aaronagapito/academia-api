package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.CategoriaLancamento;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Balanço financeiro de um mês.
 */
public record BalancoResponse(
        String mes,
        Receitas receitas,
        Despesas despesas,
        BigDecimal resultado,
        String situacao
) {

    /**
     * Receitas do mês, separadas por origem.
     * "reembolsosAgendamentos" é subtraído do total.
     */
    public record Receitas(
            BigDecimal mensalidades,
            BigDecimal agendamentosDiaria,
            BigDecimal reembolsosAgendamentos,
            BigDecimal vendasLanchonete,
            BigDecimal vendasLoja,
            BigDecimal outrasReceitas,
            BigDecimal total
    ) {
    }

    public record Despesas(
            Map<CategoriaLancamento, BigDecimal> porCategoria,
            BigDecimal total
    ) {
    }
}
