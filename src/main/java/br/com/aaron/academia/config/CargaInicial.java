package br.com.aaron.academia.config;

import br.com.aaron.academia.model.Agendamento;
import br.com.aaron.academia.model.Aula;
import br.com.aaron.academia.model.CategoriaLancamento;
import br.com.aaron.academia.model.Cliente;
import br.com.aaron.academia.model.FormaPagamento;
import br.com.aaron.academia.model.Perfil;
import br.com.aaron.academia.model.Lancamento;
import br.com.aaron.academia.model.Produto;
import br.com.aaron.academia.model.Venda;
import br.com.aaron.academia.model.Sala;
import br.com.aaron.academia.model.TipoSala;
import br.com.aaron.academia.model.Usuario;
import br.com.aaron.academia.repository.AgendamentoRepository;
import br.com.aaron.academia.repository.AulaRepository;
import br.com.aaron.academia.repository.ClienteRepository;
import br.com.aaron.academia.repository.LancamentoRepository;
import br.com.aaron.academia.repository.ProdutoRepository;
import br.com.aaron.academia.repository.SalaRepository;
import br.com.aaron.academia.repository.UsuarioRepository;
import br.com.aaron.academia.repository.VendaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;

/**
 * Cria usuários, aulas, agendamentos, uma venda e lançamentos financeiros de exemplo
 * sempre que a aplicação inicia.
 *
 * Os clientes, as salas e os produtos vêm do arquivo data.sql. As aulas ficam aqui
 * porque precisam de datas futuras: elas são marcadas para "amanhã",
 * contando a partir do dia em que o projeto é executado.
 */
@Component
public class CargaInicial implements CommandLineRunner {

    private final SalaRepository salaRepository;
    private final AulaRepository aulaRepository;
    private final ClienteRepository clienteRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final ProdutoRepository produtoRepository;
    private final VendaRepository vendaRepository;
    private final LancamentoRepository lancamentoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder codificadorDeSenha;

    public CargaInicial(SalaRepository salaRepository, AulaRepository aulaRepository,
                        ClienteRepository clienteRepository, AgendamentoRepository agendamentoRepository,
                        ProdutoRepository produtoRepository, VendaRepository vendaRepository,
                        LancamentoRepository lancamentoRepository, UsuarioRepository usuarioRepository,
                        PasswordEncoder codificadorDeSenha) {
        this.salaRepository = salaRepository;
        this.aulaRepository = aulaRepository;
        this.clienteRepository = clienteRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.produtoRepository = produtoRepository;
        this.vendaRepository = vendaRepository;
        this.lancamentoRepository = lancamentoRepository;
        this.usuarioRepository = usuarioRepository;
        this.codificadorDeSenha = codificadorDeSenha;
    }

    @Override
    public void run(String... args) {
        // Usuários de demonstração (senhas fictícias, apenas para testar a API)
        if (usuarioRepository.count() == 0) {
            usuarioRepository.save(new Usuario("Administrador", "admin",
                    codificadorDeSenha.encode("admin123"), Perfil.ADMINISTRADOR));
            usuarioRepository.save(new Usuario("Recepção", "recepcao",
                    codificadorDeSenha.encode("recepcao123"), Perfil.FUNCIONARIO));
        }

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

        // Venda de exemplo na lanchonete: a Ana levou 2 águas e 1 barra de proteína
        Produto agua = produtoRepository.findById(1L).orElseThrow();
        Produto barra = produtoRepository.findById(2L).orElseThrow();
        Venda venda = new Venda(ana, FormaPagamento.PIX, agora);
        venda.adicionarItem(agua, 2);
        venda.adicionarItem(barra, 1);
        vendaRepository.save(venda);
        produtoRepository.save(agua);  // grava o estoque já descontado
        produtoRepository.save(barra);

        // Financeiro do mês atual: mensalidade da Ana (plano mensal) e despesas fixas.
        // A data é o dia 1º do mês, para valer em qualquer dia em que o projeto rodar.
        LocalDate primeiroDia = YearMonth.now().atDay(1);
        lancamentoRepository.save(Lancamento.mensalidade(ana, YearMonth.now().toString(), new BigDecimal("120.00"), primeiroDia));
        lancamentoRepository.save(new Lancamento(CategoriaLancamento.ALUGUEL, "Aluguel do imóvel", new BigDecimal("1200.00"), primeiroDia));
        lancamentoRepository.save(new Lancamento(CategoriaLancamento.ENERGIA, "Conta de energia", new BigDecimal("280.00"), primeiroDia));
        lancamentoRepository.save(new Lancamento(CategoriaLancamento.AGUA, "Conta de água", new BigDecimal("90.00"), primeiroDia));
    }
}
