package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.Setor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Ranking dos produtos mais vendidos em um mês (vendas concluídas).
 */
public record RelatorioProdutosResponse(
        String mes,
        List<ProdutoVendido> produtos,
        long totalItensVendidos,
        BigDecimal receitaTotal
) {

    public record ProdutoVendido(
            int posicao,
            Long produtoId,
            String produto,
            Setor setor,
            long quantidade,
            BigDecimal receita
    ) {
    }
}
