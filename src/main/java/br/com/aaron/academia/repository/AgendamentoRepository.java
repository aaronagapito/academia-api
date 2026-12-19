package br.com.aaron.academia.repository;

import br.com.aaron.academia.model.Agendamento;
import br.com.aaron.academia.model.StatusAgendamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    // Quantas vagas da aula estão ocupadas (agendamentos preliminares ou confirmados)
    long countByAulaIdAndStatusIn(Long aulaId, List<StatusAgendamento> status);

    // O cliente já tem um agendamento ativo nesta aula?
    boolean existsByClienteIdAndAulaIdAndStatusIn(Long clienteId, Long aulaId, List<StatusAgendamento> status);

    // Agendamentos ativos do cliente (para verificar choque de horário)
    List<Agendamento> findByClienteIdAndStatusIn(Long clienteId, List<StatusAgendamento> status);

    // Agendamentos ativos de uma aula (para cancelar todos quando a aula é cancelada)
    List<Agendamento> findByAulaIdAndStatusIn(Long aulaId, List<StatusAgendamento> status);

    List<Agendamento> findAllByOrderByIdDesc();

    List<Agendamento> findByClienteIdOrderByIdDesc(Long clienteId);

    List<Agendamento> findByAulaIdOrderByIdAsc(Long aulaId);

    // Para o balanço: pagamentos confirmados e reembolsos dentro de um período
    List<Agendamento> findByDataHoraConfirmacaoBetween(LocalDateTime inicio, LocalDateTime fim);

    List<Agendamento> findByDataHoraCancelamentoBetween(LocalDateTime inicio, LocalDateTime fim);
}
