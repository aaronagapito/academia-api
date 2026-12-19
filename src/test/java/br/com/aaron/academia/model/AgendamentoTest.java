package br.com.aaron.academia.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de unidade das regras de confirmação e cancelamento do Agendamento.
 * Não usam Spring nem banco: só a classe Java, por isso rodam em milissegundos.
 */
class AgendamentoTest {

    private static final BigDecimal VALOR_DIARIA = new BigDecimal("30.00");

    private final LocalDateTime agora = LocalDateTime.of(2026, 12, 10, 9, 0);

    private Agendamento agendamentoParaAulaEm(LocalDateTime inicioDaAula) {
        Cliente cliente = new Cliente("Cliente Teste", "12345678901", null, null, TipoPlano.DIARIA);
        Aula aula = new Aula(new Sala(), inicioDaAula, 60, "Instrutor");
        return new Agendamento(cliente, aula, agora);
    }

    @Test
    @DisplayName("Um agendamento novo começa como preliminar")
    void novoAgendamentoComecaPreliminar() {
        Agendamento agendamento = agendamentoParaAulaEm(agora.plusDays(5));

        assertThat(agendamento.getStatus()).isEqualTo(StatusAgendamento.PRELIMINAR);
        assertThat(agendamento.getValorPago()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("Confirmar registra o valor pago e muda para confirmado")
    void confirmarRegistraPagamento() {
        Agendamento agendamento = agendamentoParaAulaEm(agora.plusDays(5));

        agendamento.confirmar(VALOR_DIARIA, agora);

        assertThat(agendamento.getStatus()).isEqualTo(StatusAgendamento.CONFIRMADO);
        assertThat(agendamento.getValorPago()).isEqualByComparingTo("30.00");
        assertThat(agendamento.getDataHoraConfirmacao()).isEqualTo(agora);
    }

    @Test
    @DisplayName("Não é possível confirmar duas vezes")
    void naoConfirmaDuasVezes() {
        Agendamento agendamento = agendamentoParaAulaEm(agora.plusDays(5));
        agendamento.confirmar(VALOR_DIARIA, agora);

        assertThatThrownBy(() -> agendamento.confirmar(VALOR_DIARIA, agora))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Não é possível confirmar depois que a aula começou")
    void naoConfirmaAulaQueJaComecou() {
        Agendamento agendamento = agendamentoParaAulaEm(agora.plusHours(1));

        assertThatThrownBy(() -> agendamento.confirmar(VALOR_DIARIA, agora.plusHours(2)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Cancelar confirmado com 3 dias ou mais de antecedência devolve 50%")
    void cancelamentoComAntecedenciaDevolveMetade() {
        Agendamento agendamento = agendamentoParaAulaEm(agora.plusDays(5));
        agendamento.confirmar(VALOR_DIARIA, agora);

        agendamento.cancelarPeloCliente(agora);

        assertThat(agendamento.getStatus()).isEqualTo(StatusAgendamento.CANCELADO_COM_REEMBOLSO);
        assertThat(agendamento.getValorReembolso()).isEqualByComparingTo("15.00");
    }

    @Test
    @DisplayName("Exatamente 3 dias de antecedência ainda dá direito ao reembolso")
    void cancelamentoNoLimiteDeTresDias() {
        Agendamento agendamento = agendamentoParaAulaEm(agora.plusDays(3));
        agendamento.confirmar(VALOR_DIARIA, agora);

        agendamento.cancelarPeloCliente(agora);

        assertThat(agendamento.getValorReembolso()).isEqualByComparingTo("15.00");
    }

    @Test
    @DisplayName("Cancelar confirmado com menos de 3 dias não devolve nada")
    void cancelamentoSemAntecedenciaNaoDevolve() {
        Agendamento agendamento = agendamentoParaAulaEm(agora.plusDays(2));
        agendamento.confirmar(VALOR_DIARIA, agora);

        agendamento.cancelarPeloCliente(agora);

        assertThat(agendamento.getStatus()).isEqualTo(StatusAgendamento.CANCELADO_SEM_REEMBOLSO);
        assertThat(agendamento.getValorReembolso()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("Cancelar um agendamento preliminar não gera reembolso")
    void cancelamentoDePreliminar() {
        Agendamento agendamento = agendamentoParaAulaEm(agora.plusDays(5));

        agendamento.cancelarPeloCliente(agora);

        assertThat(agendamento.getStatus()).isEqualTo(StatusAgendamento.CANCELADO_SEM_REEMBOLSO);
    }

    @Test
    @DisplayName("Quando a academia cancela a aula, quem pagou recebe 100%")
    void cancelamentoPelaAcademiaDevolveTudo() {
        Agendamento agendamento = agendamentoParaAulaEm(agora.plusDays(1));
        agendamento.confirmar(VALOR_DIARIA, agora);

        agendamento.cancelarPelaAcademia(agora);

        assertThat(agendamento.getStatus()).isEqualTo(StatusAgendamento.CANCELADO_COM_REEMBOLSO);
        assertThat(agendamento.getValorReembolso()).isEqualByComparingTo("30.00");
    }

    @Test
    @DisplayName("Plano mensal (R$ 0,00 pago) é cancelado sem reembolso, mesmo pela academia")
    void planoMensalCanceladoSemReembolso() {
        Agendamento agendamento = agendamentoParaAulaEm(agora.plusDays(5));
        agendamento.confirmar(BigDecimal.ZERO, agora);

        agendamento.cancelarPelaAcademia(agora);

        assertThat(agendamento.getStatus()).isEqualTo(StatusAgendamento.CANCELADO_SEM_REEMBOLSO);
    }

    @Test
    @DisplayName("Não é possível cancelar duas vezes")
    void naoCancelaDuasVezes() {
        Agendamento agendamento = agendamentoParaAulaEm(agora.plusDays(5));
        agendamento.cancelarPeloCliente(agora);

        assertThatThrownBy(() -> agendamento.cancelarPeloCliente(agora))
                .isInstanceOf(IllegalStateException.class);
    }
}
