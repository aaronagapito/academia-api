package br.com.aaron.academia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Pagamento da mensalidade de um cliente, para um mês ("2026-12").
 */
public record MensalidadeRequest(

        @NotNull(message = "O cliente é obrigatório")
        Long clienteId,

        @NotBlank(message = "O mês de referência é obrigatório")
        @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "O mês de referência deve estar no formato AAAA-MM (ex.: 2026-12)")
        String mesReferencia
) {
}
