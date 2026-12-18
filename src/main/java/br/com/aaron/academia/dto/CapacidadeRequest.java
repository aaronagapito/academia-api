package br.com.aaron.academia.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Nova capacidade de uma sala.
 */
public record CapacidadeRequest(

        @Min(value = 1, message = "A capacidade deve ser de pelo menos 1 pessoa")
        @Max(value = 100, message = "A capacidade deve ser de no máximo 100 pessoas")
        int capacidade
) {
}
