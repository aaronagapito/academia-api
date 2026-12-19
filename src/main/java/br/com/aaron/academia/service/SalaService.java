package br.com.aaron.academia.service;

import br.com.aaron.academia.dto.SalaResponse;
import br.com.aaron.academia.exception.RecursoNaoEncontradoException;
import br.com.aaron.academia.exception.RegraDeNegocioException;
import br.com.aaron.academia.model.Aula;
import br.com.aaron.academia.model.Sala;
import br.com.aaron.academia.model.StatusAgendamento;
import br.com.aaron.academia.repository.AgendamentoRepository;
import br.com.aaron.academia.repository.AulaRepository;
import br.com.aaron.academia.repository.SalaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Regras das salas.
 * As salas são fixas: só é possível consultá-las e ajustar a capacidade.
 */
@Service
public class SalaService {

    private final SalaRepository repository;
    private final AulaRepository aulaRepository;
    private final AgendamentoRepository agendamentoRepository;

    public SalaService(SalaRepository repository, AulaRepository aulaRepository, AgendamentoRepository agendamentoRepository) {
        this.repository = repository;
        this.aulaRepository = aulaRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    public List<SalaResponse> listar() {
        List<SalaResponse> resposta = new ArrayList<>();
        for (Sala sala : repository.findAllByOrderByIdAsc()) {
            resposta.add(SalaResponse.de(sala));
        }
        return resposta;
    }

    public SalaResponse buscarPorId(Long id) {
        return SalaResponse.de(encontrar(id));
    }

    @Transactional
    public SalaResponse alterarCapacidade(Long id, int novaCapacidade) {
        Sala sala = encontrar(id);

        // Regra: a capacidade não pode ficar menor que o número de alunos já agendados
        // em alguma aula futura desta sala
        List<Aula> aulasFuturas = aulaRepository.findBySalaIdAndAtivaTrueAndDataHoraInicioBetweenOrderByDataHoraInicioAsc(
                sala.getId(), LocalDateTime.now(), LocalDateTime.now().plusYears(1));
        for (Aula aula : aulasFuturas) {
            long ocupadas = agendamentoRepository.countByAulaIdAndStatusIn(aula.getId(), StatusAgendamento.ATIVOS);
            if (ocupadas > novaCapacidade) {
                throw new RegraDeNegocioException("A aula " + aula.getId() + " desta sala já tem " + ocupadas
                        + " alunos agendados; a capacidade não pode ser menor que isso");
            }
        }

        sala.setCapacidade(novaCapacidade);
        return SalaResponse.de(repository.save(sala));
    }

    // Também é usado pelo AulaService para achar a sala de uma aula
    public Sala encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sala " + id + " não encontrada"));
    }
}
