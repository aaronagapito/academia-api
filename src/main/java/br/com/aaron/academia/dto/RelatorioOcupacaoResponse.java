package br.com.aaron.academia.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Taxa de ocupação das salas em um mês: quantas vagas foram oferecidas
 * nas aulas e quantas foram de fato reservadas.
 */
public record RelatorioOcupacaoResponse(
        String mes,
        List<OcupacaoSala> salas,
        int totalAulas,
        long totalVagasOfertadas,
        long totalVagasOcupadas,
        BigDecimal taxaOcupacaoGeral
) {

    public record OcupacaoSala(
            Long salaId,
            String sala,
            int capacidade,
            int aulas,
            long vagasOfertadas,
            long vagasOcupadas,
            BigDecimal taxaOcupacao
    ) {
    }
}
