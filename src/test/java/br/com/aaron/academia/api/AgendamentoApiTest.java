package br.com.aaron.academia.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AgendamentoApiTest extends TesteDeApi {

    @Test
    @DisplayName("Fluxo completo: agendar, confirmar (diária R$ 30) e cancelar com antecedência (reembolso de R$ 15)")
    void fluxoCompletoComReembolso() throws Exception {
        long cliente = criarCliente("DIARIA");
        long aula = criarAula(MUSCULACAO, diaUnico(), "18:00", 60);

        long agendamento = agendar(cliente, aula);
        fazerGet("/aulas/" + aula).andExpect(jsonPath("$.vagasOcupadas").value(1));

        fazerPatch("/agendamentos/" + agendamento + "/confirmar")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMADO"))
                .andExpect(jsonPath("$.valorPago").value(30.0));

        fazerPatch("/agendamentos/" + agendamento + "/cancelar")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO_COM_REEMBOLSO"))
                .andExpect(jsonPath("$.valorReembolso").value(15.0));

        fazerGet("/aulas/" + aula).andExpect(jsonPath("$.vagasOcupadas").value(0));
    }

    @Test
    @DisplayName("Cliente do plano mensal confirma sem pagar nada")
    void planoMensalNaoPaga() throws Exception {
        long cliente = criarCliente("MENSAL");
        long agendamento = agendar(cliente, criarAula(MUSCULACAO, diaUnico(), "19:00", 60));

        fazerPatch("/agendamentos/" + agendamento + "/confirmar")
                .andExpect(jsonPath("$.valorPago").value(0.0));
    }

    @Test
    @DisplayName("Cancelar com menos de 3 dias de antecedência não gera reembolso")
    void cancelamentoSemAntecedencia() throws Exception {
        long cliente = criarCliente("DIARIA");
        // Amanhã às 05h00, na sala de musculação (horário sem aulas de exemplo)
        long aula = criarAula(MUSCULACAO, LocalDate.now().plusDays(1), "05:00", 30);
        long agendamento = agendar(cliente, aula);
        fazerPatch("/agendamentos/" + agendamento + "/confirmar");

        fazerPatch("/agendamentos/" + agendamento + "/cancelar")
                .andExpect(jsonPath("$.status").value("CANCELADO_SEM_REEMBOLSO"))
                .andExpect(jsonPath("$.valorReembolso").value(0.0));
    }

    @Test
    @DisplayName("O mesmo cliente não pode agendar a mesma aula duas vezes")
    void naoAgendaDuasVezes() throws Exception {
        long cliente = criarCliente("DIARIA");
        long aula = criarAula(PILATES, diaUnico(), "10:00", 60);
        agendar(cliente, aula);

        fazerPost("/agendamentos", """
                {"clienteId": %d, "aulaId": %d}
                """.formatted(cliente, aula))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("O cliente já tem um agendamento nesta aula"));
    }

    @Test
    @DisplayName("O cliente não pode estar em duas aulas no mesmo horário")
    void naoAgendaAulasSobrepostas() throws Exception {
        LocalDate dia = diaUnico();
        long cliente = criarCliente("DIARIA");
        agendar(cliente, criarAula(PILATES, dia, "07:00", 60));
        long musculacao = criarAula(MUSCULACAO, dia, "07:30", 60);

        fazerPost("/agendamentos", """
                {"clienteId": %d, "aulaId": %d}
                """.formatted(cliente, musculacao))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", startsWith("O cliente já tem uma aula de Pilates")));
    }

    @Test
    @DisplayName("Aula lotada não aceita novos agendamentos")
    void aulaLotada() throws Exception {
        int capacidadeOriginal = lerCampo(fazerGet("/salas/" + SPINNING), "$.capacidade");
        try {
            fazerPatch("/salas/" + SPINNING + "/capacidade", "{\"capacidade\": 1}").andExpect(status().isOk());
            long aula = criarAula(SPINNING, diaUnico(), "06:00", 45);
            agendar(criarCliente("DIARIA"), aula);

            fazerPost("/agendamentos", """
                    {"clienteId": %d, "aulaId": %d}
                    """.formatted(criarCliente("DIARIA"), aula))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.mensagem").value("Não há vagas disponíveis nesta aula"));
        } finally {
            fazerPatch("/salas/" + SPINNING + "/capacidade", "{\"capacidade\": " + capacidadeOriginal + "}");
        }
    }

    @Test
    @DisplayName("Quando a academia cancela a aula, os agendamentos são cancelados com reembolso integral")
    void cancelamentoDaAulaPelaAcademia() throws Exception {
        long cliente = criarCliente("DIARIA");
        long aula = criarAula(FIT_DANCE, diaUnico(), "20:00", 60);
        long agendamento = agendar(cliente, aula);
        fazerPatch("/agendamentos/" + agendamento + "/confirmar");

        fazerDelete("/aulas/" + aula).andExpect(status().isNoContent());

        fazerGet("/agendamentos/" + agendamento)
                .andExpect(jsonPath("$.status").value("CANCELADO_COM_REEMBOLSO"))
                .andExpect(jsonPath("$.valorReembolso").value(30.0));
    }
}
