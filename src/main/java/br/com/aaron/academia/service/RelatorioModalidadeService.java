package br.com.aaron.academia.service;

import br.com.aaron.academia.dto.RelatorioModalidadeResponse;
import br.com.aaron.academia.dto.RelatorioModalidadeResponse.ReceitaModalidade;
import br.com.aaron.academia.model.Agendamento;
import br.com.aaron.academia.model.Sala;
import br.com.aaron.academia.repository.AgendamentoRepository;
import br.com.aaron.academia.repository.SalaRepository;
import br.com.aaron.academia.util.Percentual;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Relatório de receita por modalidade.
 *
 * Usa o mesmo critério do balanço, para que os números batam:
 * - o pagamento conta no mês em que o agendamento foi confirmado;
 * - o reembolso é descontado no mês em que o agendamento foi cancelado.
 * A soma das receitas líquidas é igual a "agendamentos - reembolsos" do balanço.
 */
@Service
public class RelatorioModalidadeService {

    private final SalaRepository salaRepository;
    private final AgendamentoRepository agendamentoRepository;

    public RelatorioModalidadeService(SalaRepository salaRepository, AgendamentoRepository agendamentoRepository) {
        this.salaRepository = salaRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    @Transactional(readOnly = true)
    public RelatorioModalidadeResponse gerar(YearMonth mes) {
        LocalDateTime inicio = mes.atDay(1).atStartOfDay();
        LocalDateTime fim = mes.plusMonths(1).atDay(1).atStartOfDay();

        // Somas por sala (a chave é o id da sala)
        Map<Long, Long> confirmados = new HashMap<>();
        Map<Long, BigDecimal> bruto = new HashMap<>();
        Map<Long, BigDecimal> reembolsos = new HashMap<>();

        for (Agendamento agendamento : agendamentoRepository.findByDataHoraConfirmacaoBetween(inicio, fim)) {
            Long salaId = agendamento.getAula().getSala().getId();
            confirmados.put(salaId, confirmados.getOrDefault(salaId, 0L) + 1);
            bruto.put(salaId, bruto.getOrDefault(salaId, BigDecimal.ZERO).add(agendamento.getValorPago()));
        }
        for (Agendamento agendamento : agendamentoRepository.findByDataHoraCancelamentoBetween(inicio, fim)) {
            Long salaId = agendamento.getAula().getSala().getId();
            reembolsos.put(salaId, reembolsos.getOrDefault(salaId, BigDecimal.ZERO).add(agendamento.getValorReembolso()));
        }

        // Totais (necessários antes, para calcular a participação de cada modalidade)
        BigDecimal totalBruto = BigDecimal.ZERO;
        BigDecimal totalReembolsos = BigDecimal.ZERO;
        for (BigDecimal valor : bruto.values()) {
            totalBruto = totalBruto.add(valor);
        }
        for (BigDecimal valor : reembolsos.values()) {
            totalReembolsos = totalReembolsos.add(valor);
        }
        BigDecimal totalLiquido = totalBruto.subtract(totalReembolsos);

        List<ReceitaModalidade> modalidades = new ArrayList<>();
        for (Sala sala : salaRepository.findAllByOrderByIdAsc()) {
            BigDecimal receitaBruta = bruto.getOrDefault(sala.getId(), BigDecimal.ZERO);
            BigDecimal reembolsado = reembolsos.getOrDefault(sala.getId(), BigDecimal.ZERO);
            BigDecimal receitaLiquida = receitaBruta.subtract(reembolsado);

            modalidades.add(new ReceitaModalidade(sala.getId(), sala.getNome(),
                    confirmados.getOrDefault(sala.getId(), 0L),
                    receitaBruta, reembolsado, receitaLiquida,
                    Percentual.de(receitaLiquida.max(BigDecimal.ZERO), totalLiquido)));
        }

        return new RelatorioModalidadeResponse(mes.toString(), modalidades, totalBruto, totalReembolsos, totalLiquido);
    }
}
