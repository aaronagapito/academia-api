package br.com.aaron.academia.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * Dados para marcar ou alterar uma aula.
 * A data e hora seguem o formato "2026-12-20T07:00:00".
 */
public record AulaRequest(

        @NotNull(message = "A sala é obrigatória")
        Long salaId,

        @NotNull(message = "A data e hora de início são obrigatórias")
        @Future(message = "A aula deve ser marcada para uma data futura")
        LocalDateTime dataHoraInicio,

        @Min(value = 30, message = "A aula deve durar pelo menos 30 minutos")
        @Max(value = 180, message = "A aula deve durar no máximo 180 minutos")
        int duracaoMinutos,

        @NotBlank(message = "O instrutor é obrigatório")
        String instrutor
) {
}
