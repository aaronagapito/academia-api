package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.CategoriaLancamento;
import br.com.aaron.academia.model.Lancamento;
import br.com.aaron.academia.model.TipoLancamento;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LancamentoResponse(
        Long id,
        TipoLancamento tipo,
        CategoriaLancamento categoria,
        String descricao,
        BigDecimal valor,
        LocalDate data,
        Long clienteId,
        String clienteNome,
        String mesReferencia
) {

    public static LancamentoResponse de(Lancamento lancamento) {
        Long clienteId = null;
        String clienteNome = null;
        if (lancamento.getCliente() != null) {
            clienteId = lancamento.getCliente().getId();
            clienteNome = lancamento.getCliente().getNome();
        }
        return new LancamentoResponse(
                lancamento.getId(),
                lancamento.getTipo(),
                lancamento.getCategoria(),
                lancamento.getDescricao(),
                lancamento.getValor(),
                lancamento.getData(),
                clienteId,
                clienteNome,
                lancamento.getMesReferencia()
        );
    }
}
