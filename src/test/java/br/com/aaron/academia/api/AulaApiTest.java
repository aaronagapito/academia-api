package br.com.aaron.academia.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AulaApiTest extends TesteDeApi {

    @Test
    @DisplayName("Não é possível marcar duas aulas ao mesmo tempo na mesma sala")
    void conflitoNaMesmaSala() throws Exception {
        LocalDate dia = diaUnico();
        criarAula(FIT_DANCE, dia, "10:00", 60);

        fazerPost("/aulas", """
                {"salaId": %d, "dataHoraInicio": "%sT10:30:00", "duracaoMinutos": 60, "instrutor": "Outro"}
                """.formatted(FIT_DANCE, dia))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", startsWith("A sala Fit Dance já tem uma aula")));
    }

    @Test
    @DisplayName("O mesmo horário em outra sala é permitido")
    void mesmoHorarioEmOutraSala() throws Exception {
        LocalDate dia = diaUnico();
        criarAula(FIT_DANCE, dia, "10:00", 60);

        criarAula(MUSCULACAO, dia, "10:00", 60);
    }

    @Test
    @DisplayName("Uma aula pode começar exatamente quando a anterior termina")
    void aulasEmSequencia() throws Exception {
        LocalDate dia = diaUnico();
        criarAula(PILATES, dia, "07:00", 60);

        criarAula(PILATES, dia, "08:00", 60);
    }

    @Test
    @DisplayName("Aula no passado ou com duração inválida devolve 400")
    void validaAula() throws Exception {
        fazerPost("/aulas", """
                {"salaId": 1, "dataHoraInicio": "2020-01-01T10:00:00", "duracaoMinutos": 20, "instrutor": ""}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes.length()").value(3));
    }

    @Test
    @DisplayName("Uma aula nova tem todas as vagas da sala disponíveis")
    void vagasIniciais() throws Exception {
        long aula = criarAula(PILATES, diaUnico(), "09:00", 60);
        int capacidade = lerCampo(fazerGet("/salas/" + PILATES), "$.capacidade");

        fazerGet("/aulas/" + aula)
                .andExpect(jsonPath("$.vagasOcupadas").value(0))
                .andExpect(jsonPath("$.vagasDisponiveis").value(capacidade));
    }
}
