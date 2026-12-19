package br.com.aaron.academia.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Quantidade de unidades que chegaram para repor o estoque.
 * Se o custo da compra for informado, ele é lançado como despesa (COMPRA_ESTOQUE).
 */
public record ReposicaoRequest(

        @NotNull(message = "A quantidade é obrigatória")
        @Min(value = 1, message = "A reposição deve ser de pelo menos 1 unidade")
        @Max(value = 10000, message = "A reposição deve ser de no máximo 10000 unidades")
        Integer quantidade,

        @DecimalMin(value = "0.01", message = "O custo da compra deve ser maior que zero")
        BigDecimal custoTotal
) {
}
