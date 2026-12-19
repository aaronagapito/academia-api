package br.com.aaron.academia.config;

import br.com.aaron.academia.model.Agendamento;
import br.com.aaron.academia.model.Aula;
import br.com.aaron.academia.model.Cliente;
import br.com.aaron.academia.model.Sala;
import br.com.aaron.academia.model.TipoSala;
import br.com.aaron.academia.repository.AgendamentoRepository;
import br.com.aaron.academia.repository.AulaRepository;
import br.com.aaron.academia.repository.ClienteRepository;
import br.com.aaron.academia.repository.SalaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Cria aulas e agendamentos de exemplo sempre que a aplicação inicia.
 *
 * Os clientes e as salas vêm do arquivo data.sql. As aulas ficam aqui
 * porque precisam de datas futuras: elas são marcadas para "amanhã",
 * contando a partir do dia em que o projeto é executado.
 */
@Component
public class CargaInicial implements CommandLineRunner {

    private final SalaRepository salaRepository;
    private final AulaRepository aulaRepository;
    private final ClienteRepository clienteRepository;
    private final AgendamentoRepository agendamentoRepository;

    public CargaInicial(SalaRepository salaRepository, AulaRepository aulaRepository,
                        ClienteRepository clienteRepository, AgendamentoRepository agendamentoRepository) {
        this.salaRepository = salaRepository;
        this.aulaRepository = aulaRepository;
        this.clienteRepository = clienteRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    @Override
    public void run(String... args) {
        if (aulaRepository.count() > 0) {
            return; // já existem aulas, não precisa criar
        }

        LocalDate amanha = LocalDate.now().plusDays(1);

        Sala spinning = salaRepository.findByTipo(TipoSala.SPINNING).orElseThrow();
        Sala fitDance = salaRepository.findByTipo(TipoSala.FIT_DANCE).orElseThrow();
        Sala pilates = salaRepository.findByTipo(TipoSala.PILATES).orElseThrow();

        Aula pilatesManha = aulaRepository.save(new Aula(pilates, amanha.atTime(LocalTime.of(7, 0)), 60, "Júlia Rocha"));
        Aula spinningManha = aulaRepository.save(new Aula(spinning, amanha.atTime(LocalTime.of(8, 0)), 45, "Marcos Silva"));
        aulaRepository.save(new Aula(fitDance, amanha.atTime(LocalTime.of(18, 30)), 60, "Paula Reis"));
        aulaRepository.save(new Aula(spinning, amanha.atTime(LocalTime.of(19, 0)), 45, "Marcos Silva"));

        // Agendamentos de exemplo: a Ana (plano mensal) já confirmou o Pilates;
        // o Bruno (diária) reservou o Spinning, mas ainda não confirmou
        LocalDateTime agora = LocalDateTime.now();
        Cliente ana = clienteRepository.findById(1L).orElseThrow();
        Cliente bruno = clienteRepository.findById(2L).orElseThrow();

        Agendamento agendamentoAna = new Agendamento(ana, pilatesManha, agora);
        agendamentoAna.confirmar(BigDecimal.ZERO, agora);
        agendamentoRepository.save(agendamentoAna);

        agendamentoRepository.save(new Agendamento(bruno, spinningManha, agora));
    }
}
