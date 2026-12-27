package br.com.aaron.academia.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Receita dos agendamentos (diárias) de um mês, separada por modalidade (sala).
 */
public record RelatorioModalidadeResponse(
        String mes,
        List<ReceitaModalidade> modalidades,
        BigDecimal totalBruto,
        BigDecimal totalReembolsos,
        BigDecimal totalLiquido
) {

    public record ReceitaModalidade(
            Long salaId,
            String modalidade,
            long agendamentosConfirmados,
            BigDecimal receitaBruta,
            BigDecimal reembolsos,
            BigDecimal receitaLiquida,
            BigDecimal participacao
    ) {
    }
}
