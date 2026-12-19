package br.com.aaron.academia.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class VendaApiTest extends TesteDeApi {

    @Test
    @DisplayName("A venda calcula o total e baixa o estoque")
    void vendaBaixaEstoque() throws Exception {
        long agua = criarProduto("LANCHONETE", "3.00", 20);
        long toalha = criarProduto("LOJA", "35.00", 5);

        fazerPost("/vendas", """
                {"formaPagamento": "PIX", "itens": [
                  {"produtoId": %d, "quantidade": 2},
                  {"produtoId": %d, "quantidade": 1}
                ]}
                """.formatted(agua, toalha))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valorTotal").value(41.0))
                .andExpect(jsonPath("$.clienteId").value(nullValue()));

        assertThat(estoqueDo(agua)).isEqualTo(18);
        assertThat(estoqueDo(toalha)).isEqualTo(4);
    }

    @Test
    @DisplayName("Se um item não tiver estoque, a venda inteira é recusada e nenhum estoque muda")
    void vendaAtomica() throws Exception {
        long agua = criarProduto("LANCHONETE", "3.00", 20);
        long luva = criarProduto("LOJA", "49.90", 4);

        fazerPost("/vendas", """
                {"formaPagamento": "PIX", "itens": [
                  {"produtoId": %d, "quantidade": 1},
                  {"produtoId": %d, "quantidade": 50}
                ]}
                """.formatted(agua, luva))
                .andExpect(status().isBadRequest());

        assertThat(estoqueDo(agua)).isEqualTo(20);
        assertThat(estoqueDo(luva)).isEqualTo(4);
    }

    @Test
    @DisplayName("Itens repetidos do mesmo produto são somados")
    void somaItensRepetidos() throws Exception {
        long agua = criarProduto("LANCHONETE", "3.00", 20);

        fazerPost("/vendas", """
                {"formaPagamento": "DINHEIRO", "itens": [
                  {"produtoId": %d, "quantidade": 2},
                  {"produtoId": %d, "quantidade": 3}
                ]}
                """.formatted(agua, agua))
                .andExpect(jsonPath("$.itens.length()").value(1))
                .andExpect(jsonPath("$.itens[0].quantidade").value(5));

        assertThat(estoqueDo(agua)).isEqualTo(15);
    }

    @Test
    @DisplayName("Cancelar a venda devolve os produtos ao estoque")
    void cancelamentoDevolveEstoque() throws Exception {
        long agua = criarProduto("LANCHONETE", "3.00", 20);
        Integer venda = lerCampo(fazerPost("/vendas", """
                {"formaPagamento": "PIX", "itens": [{"produtoId": %d, "quantidade": 4}]}
                """.formatted(agua)), "$.id");

        fazerPatch("/vendas/" + venda + "/cancelar")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADA"));

        assertThat(estoqueDo(agua)).isEqualTo(20);
    }

    @Test
    @DisplayName("Alterar o preço do produto não muda vendas já feitas")
    void precoCongelado() throws Exception {
        long acai = criarProduto("LANCHONETE", "14.00", 10);
        Integer venda = lerCampo(fazerPost("/vendas", """
                {"formaPagamento": "PIX", "itens": [{"produtoId": %d, "quantidade": 1}]}
                """.formatted(acai)), "$.id");

        fazerPut("/produtos/" + acai, """
                {"nome": "Produto de Teste", "setor": "LANCHONETE", "preco": 15.00, "estoqueMinimo": 1}
                """).andExpect(status().isOk());

        fazerGet("/vendas/" + venda).andExpect(jsonPath("$.valorTotal").value(14.0));
    }
}
