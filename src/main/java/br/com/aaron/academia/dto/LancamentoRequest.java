package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.CategoriaLancamento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Dados de uma despesa ou de outra receita.
 * Mensalidades têm um endpoint próprio (/mensalidades).
 */
public record LancamentoRequest(

        @NotNull(message = "A categoria é obrigatória")
        CategoriaLancamento categoria,

        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 200, message = "A descrição deve ter no máximo 200 caracteres")
        String descricao,

        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
        BigDecimal valor,

        @NotNull(message = "A data é obrigatória")
        @PastOrPresent(message = "A data não pode estar no futuro")
        LocalDate data
) {
}
