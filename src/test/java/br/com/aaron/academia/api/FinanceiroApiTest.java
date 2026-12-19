package br.com.aaron.academia.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FinanceiroApiTest extends TesteDeApi {

    private final String mesAtual = YearMonth.now().toString();

    private double valorNoBalanco(String caminho) throws Exception {
        Number valor = lerCampo(fazerGet("/balanco"), caminho);
        return valor.doubleValue();
    }

    @Test
    @DisplayName("A mensalidade paga entra no balanço")
    void mensalidadeEntraNoBalanco() throws Exception {
        double antes = valorNoBalanco("$.receitas.mensalidades");
        long cliente = criarCliente("MENSAL");

        fazerPost("/mensalidades", """
                {"clienteId": %d, "mesReferencia": "%s"}
                """.formatted(cliente, mesAtual))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valor").value(120.0));

        assertThat(valorNoBalanco("$.receitas.mensalidades")).isCloseTo(antes + 120.0, within(0.001));
    }

    @Test
    @DisplayName("A mensalidade do mesmo mês não pode ser paga duas vezes")
    void mensalidadeDuplicada() throws Exception {
        long cliente = criarCliente("MENSAL");
        String json = """
                {"clienteId": %d, "mesReferencia": "%s"}
                """.formatted(cliente, mesAtual);
        fazerPost("/mensalidades", json).andExpect(status().isCreated());

        fazerPost("/mensalidades", json).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Cliente do plano diária não paga mensalidade")
    void diariaNaoPagaMensalidade() throws Exception {
        long cliente = criarCliente("DIARIA");

        fazerPost("/mensalidades", """
                {"clienteId": %d, "mesReferencia": "%s"}
                """.formatted(cliente, mesAtual))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Uma despesa aumenta o total de despesas e diminui o resultado")
    void despesaEntraNoBalanco() throws Exception {
        double despesasAntes = valorNoBalanco("$.despesas.total");
        double resultadoAntes = valorNoBalanco("$.resultado");

        fazerPost("/lancamentos", """
                {"categoria": "MANUTENCAO", "descricao": "Teste", "valor": 150.00, "data": "%s"}
                """.formatted(LocalDate.now()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("DESPESA"));

        assertThat(valorNoBalanco("$.despesas.total")).isCloseTo(despesasAntes + 150.0, within(0.001));
        assertThat(valorNoBalanco("$.resultado")).isCloseTo(resultadoAntes - 150.0, within(0.001));
    }

    @Test
    @DisplayName("Não é possível lançar em um mês já fechado")
    void mesFechado() throws Exception {
        LocalDate mesPassado = LocalDate.now().minusMonths(1);

        fazerPost("/lancamentos", """
                {"categoria": "ALUGUEL", "descricao": "Retroativo", "valor": 100.00, "data": "%s"}
                """.formatted(mesPassado))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("O reembolso de um agendamento é descontado das receitas")
    void reembolsoDescontaDoBalanco() throws Exception {
        double totalAntes = valorNoBalanco("$.receitas.total");
        long cliente = criarCliente("DIARIA");
        long agendamento = agendar(cliente, criarAula(FIT_DANCE, diaUnico(), "21:00", 60));

        fazerPatch("/agendamentos/" + agendamento + "/confirmar");
        fazerPatch("/agendamentos/" + agendamento + "/cancelar");

        // Pagou R$ 30,00 e recebeu R$ 15,00 de volta: a receita líquida sobe R$ 15,00
        assertThat(valorNoBalanco("$.receitas.total")).isCloseTo(totalAntes + 15.0, within(0.001));
    }
}
