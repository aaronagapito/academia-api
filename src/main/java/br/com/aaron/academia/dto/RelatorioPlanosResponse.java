package br.com.aaron.academia.dto;

import java.math.BigDecimal;

/**
 * Comparação entre os dois planos da academia em um mês:
 * clientes que pagam por aula (diária) e clientes com mensalidade.
 */
public record RelatorioPlanosResponse(
        String mes,
        Plano diaria,
        Plano mensal,
        BigDecimal receitaTotal
) {

    /**
     * @param clientesAtivos         clientes ativos cadastrados no plano
     * @param pagamentos             diárias pagas (agendamentos confirmados) ou mensalidades pagas no mês
     * @param receita                valor recebido no mês (no caso da diária, já descontados os reembolsos)
     * @param receitaMediaPorCliente receita dividida pelos clientes ativos do plano
     * @param participacao           percentual da receita do plano na receita total dos dois planos
     */
    public record Plano(
            long clientesAtivos,
            long pagamentos,
            BigDecimal receita,
            BigDecimal receitaMediaPorCliente,
            BigDecimal participacao
    ) {
    }
}
