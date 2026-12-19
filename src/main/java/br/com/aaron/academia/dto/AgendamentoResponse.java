package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.Agendamento;
import br.com.aaron.academia.model.StatusAgendamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Dados de um agendamento devolvidos pela API.
 */
public record AgendamentoResponse(
        Long id,
        Long clienteId,
        String clienteNome,
        Long aulaId,
        String sala,
        LocalDateTime dataHoraAula,
        StatusAgendamento status,
        LocalDateTime dataHoraCriacao,
        LocalDateTime dataHoraConfirmacao,
        LocalDateTime dataHoraCancelamento,
        BigDecimal valorPago,
        BigDecimal valorReembolso
) {

    public static AgendamentoResponse de(Agendamento agendamento) {
        return new AgendamentoResponse(
                agendamento.getId(),
                agendamento.getCliente().getId(),
                agendamento.getCliente().getNome(),
                agendamento.getAula().getId(),
                agendamento.getAula().getSala().getNome(),
                agendamento.getAula().getDataHoraInicio(),
                agendamento.getStatus(),
                agendamento.getDataHoraCriacao(),
                agendamento.getDataHoraConfirmacao(),
                agendamento.getDataHoraCancelamento(),
                agendamento.getValorPago(),
                agendamento.getValorReembolso()
        );
    }
}
