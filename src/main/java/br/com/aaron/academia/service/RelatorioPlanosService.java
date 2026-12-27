package br.com.aaron.academia.service;

import br.com.aaron.academia.dto.RelatorioPlanosResponse;
import br.com.aaron.academia.dto.RelatorioPlanosResponse.Plano;
import br.com.aaron.academia.model.Agendamento;
import br.com.aaron.academia.model.CategoriaLancamento;
import br.com.aaron.academia.model.Lancamento;
import br.com.aaron.academia.model.TipoPlano;
import br.com.aaron.academia.repository.AgendamentoRepository;
import br.com.aaron.academia.repository.ClienteRepository;
import br.com.aaron.academia.repository.LancamentoRepository;
import br.com.aaron.academia.util.Percentual;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 * Relatório comparativo diária x mensalidade.
 *
 * - Diária: agendamentos confirmados no mês com valor pago (clientes do plano
 *   mensal confirmam com R$ 0,00 e por isso não entram), menos os reembolsos do mês.
 * - Mensal: mensalidades lançadas no mês.
 * Os critérios são os mesmos do balanço.
 */
@Service
public class RelatorioPlanosService {

    private final ClienteRepository clienteRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final LancamentoRepository lancamentoRepository;

    public RelatorioPlanosService(ClienteRepository clienteRepository,
                                  AgendamentoRepository agendamentoRepository,
                                  LancamentoRepository lancamentoRepository) {
        this.clienteRepository = clienteRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.lancamentoRepository = lancamentoRepository;
    }

    @Transactional(readOnly = true)
    public RelatorioPlanosResponse gerar(YearMonth mes) {
        LocalDateTime inicio = mes.atDay(1).atStartOfDay();
        LocalDateTime fim = mes.plusMonths(1).atDay(1).atStartOfDay();

        // Diárias pagas e reembolsos
        long diariasPagas = 0;
        BigDecimal receitaDiaria = BigDecimal.ZERO;
        for (Agendamento agendamento : agendamentoRepository.findByDataHoraConfirmacaoBetween(inicio, fim)) {
            if (agendamento.getValorPago().compareTo(BigDecimal.ZERO) > 0) {
                diariasPagas++;
                receitaDiaria = receitaDiaria.add(agendamento.getValorPago());
            }
        }
        for (Agendamento agendamento : agendamentoRepository.findByDataHoraCancelamentoBetween(inicio, fim)) {
            receitaDiaria = receitaDiaria.subtract(agendamento.getValorReembolso());
        }

        // Mensalidades pagas
        long mensalidadesPagas = 0;
        BigDecimal receitaMensal = BigDecimal.ZERO;
        for (Lancamento lancamento : lancamentoRepository.findByDataBetweenOrderByDataAscIdAsc(mes.atDay(1), mes.atEndOfMonth())) {
            if (lancamento.getCategoria() == CategoriaLancamento.MENSALIDADE) {
                mensalidadesPagas++;
                receitaMensal = receitaMensal.add(lancamento.getValor());
            }
        }

        BigDecimal receitaTotal = receitaDiaria.add(receitaMensal);

        long clientesDiaria = clienteRepository.findByAtivoTrueAndPlanoOrderByNomeAsc(TipoPlano.DIARIA).size();
        long clientesMensal = clienteRepository.findByAtivoTrueAndPlanoOrderByNomeAsc(TipoPlano.MENSAL).size();

        Plano diaria = new Plano(clientesDiaria, diariasPagas, receitaDiaria,
                mediaPorCliente(receitaDiaria, clientesDiaria), Percentual.de(receitaDiaria.max(BigDecimal.ZERO), receitaTotal));
        Plano mensal = new Plano(clientesMensal, mensalidadesPagas, receitaMensal,
                mediaPorCliente(receitaMensal, clientesMensal), Percentual.de(receitaMensal, receitaTotal));

        return new RelatorioPlanosResponse(mes.toString(), diaria, mensal, receitaTotal);
    }

    private static BigDecimal mediaPorCliente(BigDecimal receita, long clientes) {
        if (clientes == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return receita.divide(BigDecimal.valueOf(clientes), 2, RoundingMode.HALF_UP);
    }
}
