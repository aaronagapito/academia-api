package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.FormaPagamento;
import br.com.aaron.academia.model.ItemVenda;
import br.com.aaron.academia.model.StatusVenda;
import br.com.aaron.academia.model.Venda;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public record VendaResponse(
        Long id,
        Long clienteId,
        String clienteNome,
        LocalDateTime dataHora,
        FormaPagamento formaPagamento,
        StatusVenda status,
        LocalDateTime dataHoraCancelamento,
        BigDecimal valorTotal,
        List<ItemVendaResponse> itens
) {

    public static VendaResponse de(Venda venda) {
        Long clienteId = null;
        String clienteNome = null;
        if (venda.getCliente() != null) {
            clienteId = venda.getCliente().getId();
            clienteNome = venda.getCliente().getNome();
        }

        List<ItemVendaResponse> itens = new ArrayList<>();
        for (ItemVenda item : venda.getItens()) {
            itens.add(ItemVendaResponse.de(item));
        }

        return new VendaResponse(
                venda.getId(),
                clienteId,
                clienteNome,
                venda.getDataHora(),
                venda.getFormaPagamento(),
                venda.getStatus(),
                venda.getDataHoraCancelamento(),
                venda.getValorTotal(),
                itens
        );
    }
}
