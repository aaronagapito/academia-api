package br.com.aaron.academia.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Dados para criar um agendamento: qual cliente e em qual aula.
 */
public record AgendamentoRequest(

        @NotNull(message = "O cliente é obrigatório")
        Long clienteId,

        @NotNull(message = "A aula é obrigatória")
        Long aulaId
) {
}
