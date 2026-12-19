package br.com.aaron.academia.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da regra de sobreposição de horários (aula das 10h00 às 11h00).
 */
class AulaTest {

    private final LocalDateTime dezHoras = LocalDateTime.of(2026, 12, 20, 10, 0);
    private final Aula aula = new Aula(new Sala(), dezHoras, 60, "Instrutor");

    @Test
    @DisplayName("O término é o início mais a duração")
    void calculaTermino() {
        assertThat(aula.getDataHoraFim()).isEqualTo(dezHoras.plusMinutes(60));
    }

    @Test
    @DisplayName("Horário que começa no meio da aula tem conflito")
    void conflitoParcial() {
        assertThat(aula.temConflitoCom(dezHoras.plusMinutes(30), dezHoras.plusMinutes(90))).isTrue();
    }

    @Test
    @DisplayName("Horário que envolve a aula inteira tem conflito")
    void conflitoTotal() {
        assertThat(aula.temConflitoCom(dezHoras.minusMinutes(30), dezHoras.plusMinutes(90))).isTrue();
    }

    @Test
    @DisplayName("Horário que começa exatamente quando a aula termina não tem conflito")
    void horarioEmSequencia() {
        assertThat(aula.temConflitoCom(dezHoras.plusMinutes(60), dezHoras.plusMinutes(120))).isFalse();
    }

    @Test
    @DisplayName("Horário que termina exatamente quando a aula começa não tem conflito")
    void horarioAntes() {
        assertThat(aula.temConflitoCom(dezHoras.minusMinutes(60), dezHoras)).isFalse();
    }
}
