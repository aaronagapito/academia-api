package br.com.aaron.academia.service;

import br.com.aaron.academia.dto.AulaRequest;
import br.com.aaron.academia.dto.AulaResponse;
import br.com.aaron.academia.exception.RecursoNaoEncontradoException;
import br.com.aaron.academia.exception.RegraDeNegocioException;
import br.com.aaron.academia.model.Agendamento;
import br.com.aaron.academia.model.Aula;
import br.com.aaron.academia.model.Sala;
import br.com.aaron.academia.model.StatusAgendamento;
import br.com.aaron.academia.repository.AgendamentoRepository;
import br.com.aaron.academia.repository.AulaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Regras das aulas: grade de horários e conflitos de sala.
 */
@Service
public class AulaService {

    // Maior duração permitida para uma aula (mesmo valor validado no AulaRequest)
    private static final int DURACAO_MAXIMA_MINUTOS = 180;

    // Quando nenhum dia é informado, a listagem mostra as aulas dos próximos dias
    private static final int DIAS_DA_GRADE = 7;

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AulaRepository repository;
    private final SalaService salaService;
    private final AgendamentoRepository agendamentoRepository;

    public AulaService(AulaRepository repository, SalaService salaService, AgendamentoRepository agendamentoRepository) {
        this.repository = repository;
        this.salaService = salaService;
        this.agendamentoRepository = agendamentoRepository;
    }

    /**
     * Lista as aulas ativas.
     * - Se "data" for informada, mostra só as aulas daquele dia;
     *   se não, mostra as aulas de agora até os próximos 7 dias.
     * - Se "salaId" for informado, mostra só as aulas daquela sala.
     */
    public List<AulaResponse> listar(LocalDate data, Long salaId) {
        LocalDateTime inicio;
        LocalDateTime fim;
        if (data != null) {
            inicio = data.atStartOfDay();
            fim = data.plusDays(1).atStartOfDay();
        } else {
            inicio = LocalDateTime.now();
            fim = LocalDate.now().plusDays(DIAS_DA_GRADE + 1).atStartOfDay();
        }

        List<Aula> aulas;
        if (salaId != null) {
            salaService.encontrar(salaId); // responde 404 se a sala não existir
            aulas = repository.findBySalaIdAndAtivaTrueAndDataHoraInicioBetweenOrderByDataHoraInicioAsc(salaId, inicio, fim);
        } else {
            aulas = repository.findByAtivaTrueAndDataHoraInicioBetweenOrderByDataHoraInicioAsc(inicio, fim);
        }

        List<AulaResponse> resposta = new ArrayList<>();
        for (Aula aula : aulas) {
            resposta.add(montarResposta(aula));
        }
        return resposta;
    }

    public AulaResponse buscarPorId(Long id) {
        return montarResposta(encontrar(id));
    }

    @Transactional
    public AulaResponse cadastrar(AulaRequest dados) {
        Sala sala = salaService.encontrar(dados.salaId());
        verificarConflitoDeHorario(sala, dados.dataHoraInicio(), dados.duracaoMinutos(), null);

        Aula aula = new Aula(sala, dados.dataHoraInicio(), dados.duracaoMinutos(), dados.instrutor());
        return montarResposta(repository.save(aula));
    }

    @Transactional
    public AulaResponse atualizar(Long id, AulaRequest dados) {
        Aula aula = encontrar(id);
        verificarSeAindaNaoComecou(aula);

        Sala sala = salaService.encontrar(dados.salaId());
        verificarConflitoDeHorario(sala, dados.dataHoraInicio(), dados.duracaoMinutos(), aula.getId());

        // Regra: se a aula já tem alunos agendados, a nova sala precisa comportar todos
        long ocupadas = contarVagasOcupadas(aula);
        if (ocupadas > sala.getCapacidade()) {
            throw new RegraDeNegocioException("A aula tem " + ocupadas + " alunos agendados e a sala "
                    + sala.getNome() + " comporta apenas " + sala.getCapacidade());
        }

        aula.setSala(sala);
        aula.setDataHoraInicio(dados.dataHoraInicio());
        aula.setDuracaoMinutos(dados.duracaoMinutos());
        aula.setInstrutor(dados.instrutor());
        return montarResposta(repository.save(aula));
    }

    /**
     * Cancela a aula em vez de apagar do banco, para manter o histórico.
     * Os agendamentos ativos da aula também são cancelados, e quem já pagou
     * recebe o valor integral de volta (o cancelamento foi da academia).
     */
    @Transactional
    public void cancelar(Long id) {
        Aula aula = encontrar(id);
        verificarSeAindaNaoComecou(aula);
        aula.setAtiva(false);
        repository.save(aula);

        LocalDateTime agora = LocalDateTime.now();
        for (Agendamento agendamento : agendamentoRepository.findByAulaIdAndStatusIn(aula.getId(), StatusAgendamento.ATIVOS)) {
            agendamento.cancelarPelaAcademia(agora);
            agendamentoRepository.save(agendamento);
        }
    }

    private long contarVagasOcupadas(Aula aula) {
        return agendamentoRepository.countByAulaIdAndStatusIn(aula.getId(), StatusAgendamento.ATIVOS);
    }

    private AulaResponse montarResposta(Aula aula) {
        return AulaResponse.de(aula, contarVagasOcupadas(aula));
    }

    /**
     * Regra: uma sala não pode ter duas aulas ao mesmo tempo.
     * Busca as aulas da sala que poderiam se sobrepor ao novo horário
     * e confere uma por uma. "idIgnorado" serve para, na alteração,
     * a aula não ser comparada com ela mesma.
     */
    private void verificarConflitoDeHorario(Sala sala, LocalDateTime inicio, int duracaoMinutos, Long idIgnorado) {
        LocalDateTime fim = inicio.plusMinutes(duracaoMinutos);

        // Qualquer aula que comece até 180 min antes do novo início pode ainda estar acontecendo
        List<Aula> aulasProximas = repository.findBySalaIdAndAtivaTrueAndDataHoraInicioBetweenOrderByDataHoraInicioAsc(
                sala.getId(), inicio.minusMinutes(DURACAO_MAXIMA_MINUTOS), fim);

        for (Aula outra : aulasProximas) {
            boolean ehAMesmaAula = idIgnorado != null && idIgnorado.equals(outra.getId());
            if (!ehAMesmaAula && outra.temConflitoCom(inicio, fim)) {
                throw new RegraDeNegocioException("A sala " + sala.getNome() + " já tem uma aula de "
                        + outra.getDataHoraInicio().format(FORMATO_HORA) + " até "
                        + outra.getDataHoraFim().format(FORMATO_HORA));
            }
        }
    }

    // Regra: uma aula que já começou (ou terminou) não pode ser alterada nem cancelada
    private void verificarSeAindaNaoComecou(Aula aula) {
        if (!aula.getDataHoraInicio().isAfter(LocalDateTime.now())) {
            throw new RegraDeNegocioException("A aula " + aula.getId() + " já começou e não pode ser alterada");
        }
        if (!aula.isAtiva()) {
            throw new RegraDeNegocioException("A aula " + aula.getId() + " está cancelada");
        }
    }

    private Aula encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aula " + id + " não encontrada"));
    }
}
