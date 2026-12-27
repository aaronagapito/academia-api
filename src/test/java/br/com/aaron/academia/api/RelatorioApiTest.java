package br.com.aaron.academia.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes dos relatórios gerenciais.
 *
 * Como o banco é compartilhado entre os testes, cada teste lê o relatório antes,
 * faz as operações e confere a diferença ("antes" + o que foi feito = "depois").
 */
class RelatorioApiTest extends TesteDeApi {

    private final String mesAtual = YearMonth.now().toString();

    // Lê um número do JSON de um relatório
    private double numero(String url, String caminho) throws Exception {
        Number valor = lerCampo(fazerGet(url).andExpect(status().isOk()), caminho);
        return valor.doubleValue();
    }

    @Test
    @DisplayName("Ocupação: conta as vagas ofertadas e só os agendamentos ativos")
    void ocupacaoDasSalas() throws Exception {
        LocalDate dia = diaUnico();
        String url = "/relatorios/ocupacao?mes=" + YearMonth.from(dia);
        String pilates = "$.salas[3]";

        double aulasAntes = numero(url, pilates + ".aulas");
        double ofertadasAntes = numero(url, pilates + ".vagasOfertadas");
        double ocupadasAntes = numero(url, pilates + ".vagasOcupadas");

        long aula = criarAula(PILATES, dia, "06:00", 60);
        agendar(criarCliente("MENSAL"), aula);
        long confirmado = agendar(criarCliente("DIARIA"), aula);
        fazerPatch("/agendamentos/" + confirmado + "/confirmar").andExpect(status().isOk());
        long cancelado = agendar(criarCliente("DIARIA"), aula);
        fazerPatch("/agendamentos/" + cancelado + "/cancelar").andExpect(status().isOk());

        double capacidade = numero(url, pilates + ".capacidade");
        assertThat(numero(url, pilates + ".aulas")).isEqualTo(aulasAntes + 1);
        assertThat(numero(url, pilates + ".vagasOfertadas")).isEqualTo(ofertadasAntes + capacidade);
        // Preliminar e confirmado ocupam vaga; o cancelado, não
        assertThat(numero(url, pilates + ".vagasOcupadas")).isEqualTo(ocupadasAntes + 2);
    }

    @Test
    @DisplayName("Ocupação: lista todas as salas e calcula a taxa em percentual")
    void ocupacaoListaTodasAsSalas() throws Exception {
        fazerGet("/relatorios/ocupacao?mes=2020-01")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mes").value("2020-01"))
                .andExpect(jsonPath("$.salas.length()").value(4))
                .andExpect(jsonPath("$.salas[0].aulas").value(0))
                .andExpect(jsonPath("$.taxaOcupacaoGeral").value(0.0));
    }

    @Test
    @DisplayName("Receita por modalidade: soma o pagamento e desconta o reembolso na sala certa")
    void receitaPorModalidade() throws Exception {
        String url = "/relatorios/receita-por-modalidade";
        String fitDance = "$.modalidades[2]";
        double brutoAntes = numero(url, fitDance + ".receitaBruta");
        double reembolsoAntes = numero(url, fitDance + ".reembolsos");

        long agendamento = agendar(criarCliente("DIARIA"), criarAula(FIT_DANCE, diaUnico(), "20:00", 60));
        fazerPatch("/agendamentos/" + agendamento + "/confirmar").andExpect(status().isOk());
        fazerPatch("/agendamentos/" + agendamento + "/cancelar").andExpect(status().isOk());

        // Pagou R$ 30,00 e, cancelando com antecedência, recebeu R$ 15,00 de volta
        assertThat(numero(url, fitDance + ".receitaBruta")).isCloseTo(brutoAntes + 30.0, within(0.001));
        assertThat(numero(url, fitDance + ".reembolsos")).isCloseTo(reembolsoAntes + 15.0, within(0.001));
    }

    @Test
    @DisplayName("Receita por modalidade: o total líquido bate com o balanço")
    void modalidadeBateComBalanco() throws Exception {
        long agendamento = agendar(criarCliente("DIARIA"), criarAula(SPINNING, diaUnico(), "19:00", 45));
        fazerPatch("/agendamentos/" + agendamento + "/confirmar").andExpect(status().isOk());

        double liquido = numero("/relatorios/receita-por-modalidade", "$.totalLiquido");
        double agendamentos = numero("/balanco", "$.receitas.agendamentosDiaria");
        double reembolsos = numero("/balanco", "$.receitas.reembolsosAgendamentos");

        assertThat(liquido).isCloseTo(agendamentos - reembolsos, within(0.001));
    }

    @Test
    @DisplayName("Planos: diárias e mensalidades entram cada uma no seu plano")
    void diariaVersusMensalidade() throws Exception {
        String url = "/relatorios/planos";
        double clientesMensalAntes = numero(url, "$.mensal.clientesAtivos");
        double mensalidadesAntes = numero(url, "$.mensal.pagamentos");
        double receitaMensalAntes = numero(url, "$.mensal.receita");
        double diariasAntes = numero(url, "$.diaria.pagamentos");
        double receitaDiariaAntes = numero(url, "$.diaria.receita");

        long mensal = criarCliente("MENSAL");
        fazerPost("/mensalidades", """
                {"clienteId": %d, "mesReferencia": "%s"}
                """.formatted(mensal, mesAtual)).andExpect(status().isCreated());
        // O cliente mensal agenda e confirma sem pagar: não conta como diária
        long agendamentoMensal = agendar(mensal, criarAula(MUSCULACAO, diaUnico(), "08:00", 60));
        fazerPatch("/agendamentos/" + agendamentoMensal + "/confirmar").andExpect(status().isOk());

        long agendamentoDiaria = agendar(criarCliente("DIARIA"), criarAula(MUSCULACAO, diaUnico(), "09:00", 60));
        fazerPatch("/agendamentos/" + agendamentoDiaria + "/confirmar").andExpect(status().isOk());

        assertThat(numero(url, "$.mensal.clientesAtivos")).isEqualTo(clientesMensalAntes + 1);
        assertThat(numero(url, "$.mensal.pagamentos")).isEqualTo(mensalidadesAntes + 1);
        assertThat(numero(url, "$.mensal.receita")).isCloseTo(receitaMensalAntes + 120.0, within(0.001));
        assertThat(numero(url, "$.diaria.pagamentos")).isEqualTo(diariasAntes + 1);
        assertThat(numero(url, "$.diaria.receita")).isCloseTo(receitaDiariaAntes + 30.0, within(0.001));

        double total = numero(url, "$.receitaTotal");
        assertThat(total).isCloseTo(numero(url, "$.diaria.receita") + numero(url, "$.mensal.receita"), within(0.001));
    }

    @Test
    @DisplayName("Produtos: o mais vendido fica em primeiro e as vendas canceladas não contam")
    void produtosMaisVendidos() throws Exception {
        long produto = criarProduto("LOJA", "7.50", 1000);
        fazerPost("/vendas", """
                {"formaPagamento": "PIX", "itens": [{"produtoId": %d, "quantidade": 500}]}
                """.formatted(produto)).andExpect(status().isCreated());
        long vendaCancelada = ((Integer) lerCampo(fazerPost("/vendas", """
                {"formaPagamento": "DINHEIRO", "itens": [{"produtoId": %d, "quantidade": 2}]}
                """.formatted(produto)).andExpect(status().isCreated()), "$.id")).longValue();
        fazerPatch("/vendas/" + vendaCancelada + "/cancelar").andExpect(status().isOk());

        fazerGet("/relatorios/produtos-mais-vendidos?limite=5")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.produtos[0].posicao").value(1))
                .andExpect(jsonPath("$.produtos[0].produtoId").value(produto))
                .andExpect(jsonPath("$.produtos[0].quantidade").value(500))
                .andExpect(jsonPath("$.produtos[0].receita").value(3750.0))
                .andExpect(jsonPath("$.produtos.length()").value(org.hamcrest.Matchers.lessThanOrEqualTo(5)));
    }

    @Test
    @DisplayName("Produtos: limite fora do intervalo permitido é recusado")
    void limiteInvalido() throws Exception {
        fazerGet("/relatorios/produtos-mais-vendidos?limite=0").andExpect(status().isBadRequest());
        fazerGet("/relatorios/produtos-mais-vendidos?limite=51").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Mês em formato inválido é recusado")
    void mesInvalido() throws Exception {
        fazerGet("/relatorios/planos?mes=2026-13").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Relatórios são exclusivos do administrador")
    void somenteAdministrador() throws Exception {
        List<String> urls = List.of("/relatorios/ocupacao", "/relatorios/receita-por-modalidade",
                "/relatorios/planos", "/relatorios/produtos-mais-vendidos");
        for (String url : urls) {
            semAutenticacao().perform(get(url)).andExpect(status().isUnauthorized());
            semAutenticacao().perform(get(url).with(httpBasic("recepcao", "recepcao123")))
                    .andExpect(status().isForbidden());
        }
    }
}
