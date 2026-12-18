package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.Aula;

import java.time.LocalDateTime;

/**
 * Dados de uma aula devolvidos pela API.
 * As vagas disponíveis serão descontadas pelos agendamentos (Etapa 3);
 * por enquanto, são iguais à capacidade da sala.
 */
public record AulaResponse(
        Long id,
        SalaResponse sala,
        LocalDateTime dataHoraInicio,
        LocalDateTime dataHoraFim,
        int duracaoMinutos,
        String instrutor,
        int vagasDisponiveis,
        boolean ativa
) {

    public static AulaResponse de(Aula aula) {
        return new AulaResponse(
                aula.getId(),
                SalaResponse.de(aula.getSala()),
                aula.getDataHoraInicio(),
                aula.getDataHoraFim(),
                aula.getDuracaoMinutos(),
                aula.getInstrutor(),
                aula.getSala().getCapacidade(),
                aula.isAtiva()
        );
    }
}
