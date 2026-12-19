package br.com.aaron.academia.service;

import br.com.aaron.academia.dto.AgendamentoRequest;
import br.com.aaron.academia.dto.AgendamentoResponse;
import br.com.aaron.academia.exception.RecursoNaoEncontradoException;
import br.com.aaron.academia.exception.RegraDeNegocioException;
import br.com.aaron.academia.model.Agendamento;
import br.com.aaron.academia.model.Aula;
import br.com.aaron.academia.model.Cliente;
import br.com.aaron.academia.model.StatusAgendamento;
import br.com.aaron.academia.model.TipoPlano;
import br.com.aaron.academia.repository.AgendamentoRepository;
import br.com.aaron.academia.repository.AulaRepository;
import br.com.aaron.academia.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Regras dos agendamentos: reserva de vaga, confirmação com pagamento e cancelamento.
 */
@Service
public class AgendamentoService {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AgendamentoRepository repository;
    private final ClienteRepository clienteRepository;
    private final AulaRepository aulaRepository;

    // Valor cobrado de clientes do plano DIARIA, definido no application.properties
    private final BigDecimal valorDiaria;

    public AgendamentoService(AgendamentoRepository repository,
                              ClienteRepository clienteRepository,
                              AulaRepository aulaRepository,
                              @Value("${academia.valor-diaria}") BigDecimal valorDiaria) {
        this.repository = repository;
        this.clienteRepository = clienteRepository;
        this.aulaRepository = aulaRepository;
        this.valorDiaria = valorDiaria;
    }

    /**
     * Lista agendamentos. Pode filtrar por cliente, por aula ou pelos dois.
     */
    public List<AgendamentoResponse> listar(Long clienteId, Long aulaId) {
        List<Agendamento> agendamentos;
        if (clienteId != null) {
            agendamentos = repository.findByClienteIdOrderByIdDesc(clienteId);
        } else if (aulaId != null) {
            agendamentos = repository.findByAulaIdOrderByIdAsc(aulaId);
        } else {
            agendamentos = repository.findAllByOrderByIdDesc();
        }

        List<AgendamentoResponse> resposta = new ArrayList<>();
        for (Agendamento agendamento : agendamentos) {
            boolean passaNoFiltroDeAula = aulaId == null || aulaId.equals(agendamento.getAula().getId());
            if (passaNoFiltroDeAula) {
                resposta.add(AgendamentoResponse.de(agendamento));
            }
        }
        return resposta;
    }

    public AgendamentoResponse buscarPorId(Long id) {
        return AgendamentoResponse.de(encontrar(id));
    }

    /**
     * Cria um agendamento PRELIMINAR, que já guarda a vaga do cliente na aula.
     */
    @Transactional
    public AgendamentoResponse agendar(AgendamentoRequest dados) {
        LocalDateTime agora = LocalDateTime.now();

        Cliente cliente = clienteRepository.findById(dados.clienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente " + dados.clienteId() + " não encontrado"));
        Aula aula = aulaRepository.findById(dados.aulaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aula " + dados.aulaId() + " não encontrada"));

        // Regra: só clientes ativos podem agendar
        if (!cliente.isAtivo()) {
            throw new RegraDeNegocioException("O cliente " + cliente.getNome() + " está desativado");
        }

        // Regra: só aulas mantidas e que ainda não começaram
        if (!aula.isAtiva()) {
            throw new RegraDeNegocioException("A aula " + aula.getId() + " está cancelada");
        }
        if (!aula.getDataHoraInicio().isAfter(agora)) {
            throw new RegraDeNegocioException("A aula " + aula.getId() + " já começou");
        }

        // Regra: o cliente não pode agendar duas vezes a mesma aula
        if (repository.existsByClienteIdAndAulaIdAndStatusIn(cliente.getId(), aula.getId(), StatusAgendamento.ATIVOS)) {
            throw new RegraDeNegocioException("O cliente já tem um agendamento nesta aula");
        }

        // Regra: precisa haver vaga
        long ocupadas = repository.countByAulaIdAndStatusIn(aula.getId(), StatusAgendamento.ATIVOS);
        if (ocupadas >= aula.getSala().getCapacidade()) {
            throw new RegraDeNegocioException("Não há vagas disponíveis nesta aula");
        }

        // Regra: o cliente não pode estar em duas aulas ao mesmo tempo
        for (Agendamento outro : repository.findByClienteIdAndStatusIn(cliente.getId(), StatusAgendamento.ATIVOS)) {
            Aula outraAula = outro.getAula();
            if (outraAula.temConflitoCom(aula.getDataHoraInicio(), aula.getDataHoraFim())) {
                throw new RegraDeNegocioException("O cliente já tem uma aula de "
                        + outraAula.getSala().getNome() + " em "
                        + outraAula.getDataHoraInicio().format(FORMATO_HORA) + ", no mesmo horário");
            }
        }

        Agendamento agendamento = new Agendamento(cliente, aula, agora);
        return AgendamentoResponse.de(repository.save(agendamento));
    }

    /**
     * Confirma o agendamento e registra o pagamento.
     * Plano DIARIA paga o valor da diária; plano MENSAL já está coberto pela mensalidade.
     */
    @Transactional
    public AgendamentoResponse confirmar(Long id) {
        Agendamento agendamento = encontrar(id);

        BigDecimal valor = BigDecimal.ZERO;
        if (agendamento.getCliente().getPlano() == TipoPlano.DIARIA) {
            valor = valorDiaria;
        }

        try {
            agendamento.confirmar(valor, LocalDateTime.now());
        } catch (IllegalStateException erro) {
            throw new RegraDeNegocioException(erro.getMessage());
        }
        return AgendamentoResponse.de(repository.save(agendamento));
    }

    /**
     * Cancelamento pedido pelo cliente. O cálculo do reembolso fica na entidade Agendamento.
     */
    @Transactional
    public AgendamentoResponse cancelar(Long id) {
        Agendamento agendamento = encontrar(id);
        try {
            agendamento.cancelarPeloCliente(LocalDateTime.now());
        } catch (IllegalStateException erro) {
            throw new RegraDeNegocioException(erro.getMessage());
        }
        return AgendamentoResponse.de(repository.save(agendamento));
    }

    private Agendamento encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento " + id + " não encontrado"));
    }
}
