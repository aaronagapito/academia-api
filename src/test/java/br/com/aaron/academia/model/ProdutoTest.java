package br.com.aaron.academia.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProdutoTest {

    private Produto novoProduto(int estoque, int minimo) {
        return new Produto("Água", Setor.LANCHONETE, new BigDecimal("3.00"), estoque, minimo);
    }

    @Test
    @DisplayName("Baixar estoque diminui a quantidade")
    void baixaEstoque() {
        Produto produto = novoProduto(10, 2);

        produto.baixarEstoque(4);

        assertThat(produto.getQuantidadeEstoque()).isEqualTo(6);
    }

    @Test
    @DisplayName("Não é possível vender mais do que há em estoque")
    void naoDeixaEstoqueNegativo() {
        Produto produto = novoProduto(3, 1);

        assertThatThrownBy(() -> produto.baixarEstoque(4))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Estoque insuficiente");
        assertThat(produto.getQuantidadeEstoque()).isEqualTo(3);
    }

    @Test
    @DisplayName("Repor estoque soma a quantidade")
    void repoeEstoque() {
        Produto produto = novoProduto(3, 1);

        produto.reporEstoque(7);

        assertThat(produto.getQuantidadeEstoque()).isEqualTo(10);
    }

    @Test
    @DisplayName("Produto abaixo do estoque mínimo é sinalizado")
    void sinalizaEstoqueBaixo() {
        assertThat(novoProduto(2, 5).isAbaixoDoMinimo()).isTrue();
        assertThat(novoProduto(5, 5).isAbaixoDoMinimo()).isFalse();
    }
}
