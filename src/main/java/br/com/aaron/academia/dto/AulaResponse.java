package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.Aula;

import java.time.LocalDateTime;

/**
 * Dados de uma aula devolvidos pela API.
 * As vagas disponíveis são a capacidade da sala menos os agendamentos ativos.
 */
public record AulaResponse(
        Long id,
        SalaResponse sala,
        LocalDateTime dataHoraInicio,
        LocalDateTime dataHoraFim,
        int duracaoMinutos,
        String instrutor,
        int vagasOcupadas,
        int vagasDisponiveis,
        boolean ativa
) {

    public static AulaResponse de(Aula aula, long vagasOcupadas) {
        int ocupadas = (int) vagasOcupadas;
        int disponiveis = Math.max(0, aula.getSala().getCapacidade() - ocupadas);
        return new AulaResponse(
                aula.getId(),
                SalaResponse.de(aula.getSala()),
                aula.getDataHoraInicio(),
                aula.getDataHoraFim(),
                aula.getDuracaoMinutos(),
                aula.getInstrutor(),
                ocupadas,
                disponiveis,
                aula.isAtiva()
        );
    }
}
