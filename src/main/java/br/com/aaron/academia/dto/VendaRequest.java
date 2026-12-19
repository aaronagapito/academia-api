package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.FormaPagamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Dados de uma venda. O clienteId é opcional (turistas sem cadastro).
 * O @Valid faz a validação entrar também em cada item da lista.
 */
public record VendaRequest(

        Long clienteId,

        @NotNull(message = "A forma de pagamento é obrigatória (DINHEIRO, PIX, CARTAO_DEBITO ou CARTAO_CREDITO)")
        FormaPagamento formaPagamento,

        @NotEmpty(message = "A venda deve ter pelo menos um item")
        List<@Valid ItemVendaRequest> itens
) {
}
