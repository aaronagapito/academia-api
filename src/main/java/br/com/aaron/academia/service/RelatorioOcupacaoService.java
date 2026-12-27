package br.com.aaron.academia.service;

import br.com.aaron.academia.dto.RelatorioOcupacaoResponse;
import br.com.aaron.academia.dto.RelatorioOcupacaoResponse.OcupacaoSala;
import br.com.aaron.academia.model.Aula;
import br.com.aaron.academia.model.Sala;
import br.com.aaron.academia.model.StatusAgendamento;
import br.com.aaron.academia.repository.AgendamentoRepository;
import br.com.aaron.academia.repository.AulaRepository;
import br.com.aaron.academia.repository.SalaRepository;
import br.com.aaron.academia.util.Percentual;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Relatório de ocupação das salas.
 *
 * Para cada sala, considera as aulas ativas do mês:
 * - vagas ofertadas = capacidade da sala x número de aulas;
 * - vagas ocupadas  = agendamentos ativos (preliminares ou confirmados);
 * - taxa de ocupação = ocupadas / ofertadas, em percentual.
 */
@Service
public class RelatorioOcupacaoService {

    private final SalaRepository salaRepository;
    private final AulaRepository aulaRepository;
    private final AgendamentoRepository agendamentoRepository;

    public RelatorioOcupacaoService(SalaRepository salaRepository,
                                    AulaRepository aulaRepository,
                                    AgendamentoRepository agendamentoRepository) {
        this.salaRepository = salaRepository;
        this.aulaRepository = aulaRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    @Transactional(readOnly = true)
    public RelatorioOcupacaoResponse gerar(YearMonth mes) {
        LocalDateTime inicio = mes.atDay(1).atStartOfDay();
        LocalDateTime fim = mes.plusMonths(1).atDay(1).atStartOfDay().minusNanos(1);

        List<OcupacaoSala> salas = new ArrayList<>();
        int totalAulas = 0;
        long totalOfertadas = 0;
        long totalOcupadas = 0;

        // Todas as salas aparecem no relatório, mesmo as que não tiveram aulas
        for (Sala sala : salaRepository.findAllByOrderByIdAsc()) {
            List<Aula> aulas = aulaRepository
                    .findBySalaIdAndAtivaTrueAndDataHoraInicioBetweenOrderByDataHoraInicioAsc(sala.getId(), inicio, fim);

            long ocupadas = 0;
            for (Aula aula : aulas) {
                ocupadas += agendamentoRepository.countByAulaIdAndStatusIn(aula.getId(), StatusAgendamento.ATIVOS);
            }
            long ofertadas = (long) sala.getCapacidade() * aulas.size();

            salas.add(new OcupacaoSala(sala.getId(), sala.getNome(), sala.getCapacidade(),
                    aulas.size(), ofertadas, ocupadas, Percentual.de(ocupadas, ofertadas)));

            totalAulas += aulas.size();
            totalOfertadas += ofertadas;
            totalOcupadas += ocupadas;
        }

        return new RelatorioOcupacaoResponse(mes.toString(), salas, totalAulas,
                totalOfertadas, totalOcupadas, Percentual.de(totalOcupadas, totalOfertadas));
    }
}
