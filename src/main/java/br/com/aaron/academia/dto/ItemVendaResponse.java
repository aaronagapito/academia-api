package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.ItemVenda;

import java.math.BigDecimal;

public record ItemVendaResponse(
        Long produtoId,
        String produtoNome,
        int quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal
) {

    public static ItemVendaResponse de(ItemVenda item) {
        return new ItemVendaResponse(
                item.getProduto().getId(),
                item.getProduto().getNome(),
                item.getQuantidade(),
                item.getPrecoUnitario(),
                item.getSubtotal()
        );
    }
}
