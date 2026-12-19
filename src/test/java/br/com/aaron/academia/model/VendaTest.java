package br.com.aaron.academia.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VendaTest {

    private final LocalDateTime agora = LocalDateTime.of(2026, 12, 10, 15, 0);

    @Test
    @DisplayName("O total é a soma de quantidade x preço de cada item")
    void calculaTotal() {
        Produto agua = new Produto("Água", Setor.LANCHONETE, new BigDecimal("3.00"), 10, 2);
        Produto toalha = new Produto("Toalha", Setor.LOJA, new BigDecimal("35.00"), 5, 1);
        Venda venda = new Venda(null, FormaPagamento.PIX, agora);

        venda.adicionarItem(agua, 2);
        venda.adicionarItem(toalha, 1);

        assertThat(venda.getValorTotal()).isEqualByComparingTo("41.00");
        assertThat(agua.getQuantidadeEstoque()).isEqualTo(8);
        assertThat(toalha.getQuantidadeEstoque()).isEqualTo(4);
    }

    @Test
    @DisplayName("O item guarda o preço do momento da venda")
    void precoCongeladoNoItem() {
        Produto acai = new Produto("Açaí", Setor.LANCHONETE, new BigDecimal("14.00"), 10, 2);
        Venda venda = new Venda(null, FormaPagamento.DINHEIRO, agora);
        venda.adicionarItem(acai, 1);

        acai.setPreco(new BigDecimal("15.00"));

        assertThat(venda.getValorTotal()).isEqualByComparingTo("14.00");
    }

    @Test
    @DisplayName("Cancelar a venda devolve os produtos ao estoque")
    void cancelamentoDevolveEstoque() {
        Produto agua = new Produto("Água", Setor.LANCHONETE, new BigDecimal("3.00"), 10, 2);
        Venda venda = new Venda(null, FormaPagamento.PIX, agora);
        venda.adicionarItem(agua, 4);

        venda.cancelar(agora);

        assertThat(venda.getStatus()).isEqualTo(StatusVenda.CANCELADA);
        assertThat(agua.getQuantidadeEstoque()).isEqualTo(10);
    }

    @Test
    @DisplayName("Não é possível cancelar a mesma venda duas vezes")
    void naoCancelaDuasVezes() {
        Produto agua = new Produto("Água", Setor.LANCHONETE, new BigDecimal("3.00"), 10, 2);
        Venda venda = new Venda(null, FormaPagamento.PIX, agora);
        venda.adicionarItem(agua, 1);
        venda.cancelar(agora);

        assertThatThrownBy(() -> venda.cancelar(agora)).isInstanceOf(IllegalStateException.class);
        assertThat(agua.getQuantidadeEstoque()).isEqualTo(10);
    }
}
