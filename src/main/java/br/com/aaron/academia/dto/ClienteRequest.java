package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.TipoPlano;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Dados que chegam na API para cadastrar ou alterar um cliente.
 * As anotações validam os dados antes de chegarem no banco.
 * (record = classe curta do Java que só guarda dados)
 */
public record ClienteRequest(

        @NotBlank(message = "O nome é obrigatório")
        String nome,

        @NotBlank(message = "O CPF é obrigatório")
        @Pattern(regexp = "\\d{11}", message = "O CPF deve ter 11 números, sem pontos ou traço")
        String cpf,

        String telefone,

        @Email(message = "E-mail inválido")
        String email,

        @NotNull(message = "O plano é obrigatório (DIARIA ou MENSAL)")
        TipoPlano plano
) {
}
