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
import br.com.aaron.academia.model.Setor;
import br.com.aaron.academia.model.TipoPlano;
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
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;

/**
 * Dados de demonstração: usuários, clientes, produtos, aulas, agendamentos,
 * uma venda e lançamentos financeiros.
 *
 * Só roda com o perfil "demo" (ativo por padrão no desenvolvimento), para que
 * um banco de produção nunca receba dados fictícios. As salas não estão aqui
 * porque fazem parte da estrutura do sistema e são criadas pela migration V2.
 *
 * As aulas são marcadas para "amanhã", contando a partir do dia em que o
 * projeto é executado, para que sempre estejam no futuro.
 */
@Component
@Profile("demo")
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
        if (!usuarioRepository.existsByLogin("admin")) {
            usuarioRepository.save(new Usuario("Administrador", "admin",
                    codificadorDeSenha.encode("admin123"), Perfil.ADMINISTRADOR));
        }
        if (!usuarioRepository.existsByLogin("recepcao")) {
            usuarioRepository.save(new Usuario("Recepção", "recepcao",
                    codificadorDeSenha.encode("recepcao123"), Perfil.FUNCIONARIO));
        }

        if (clienteRepository.count() > 0) {
            return; // o banco já tem dados (ex.: PostgreSQL de uma execução anterior)
        }

        // Clientes de exemplo (dados inventados)
        Cliente ana = clienteRepository.save(new Cliente("Ana Souza", "11122233344", "38999990001", "ana@email.com", TipoPlano.MENSAL));
        Cliente bruno = clienteRepository.save(new Cliente("Bruno Lima", "22233344455", "38999990002", "bruno@email.com", TipoPlano.DIARIA));
        clienteRepository.save(new Cliente("Carla Mendes", "33344455566", "38999990003", "carla@email.com", TipoPlano.MENSAL));

        // Produtos da lanchonete e da loja (o suco começa abaixo do estoque mínimo)
        Produto agua = produtoRepository.save(new Produto("Água mineral 500 ml", Setor.LANCHONETE, new BigDecimal("3.00"), 48, 12));
        Produto barra = produtoRepository.save(new Produto("Barra de proteína", Setor.LANCHONETE, new BigDecimal("8.50"), 20, 5));
        produtoRepository.save(new Produto("Açaí 300 ml", Setor.LANCHONETE, new BigDecimal("14.00"), 15, 5));
        produtoRepository.save(new Produto("Suco natural 400 ml", Setor.LANCHONETE, new BigDecimal("9.00"), 3, 5));
        produtoRepository.save(new Produto("Garrafa squeeze", Setor.LOJA, new BigDecimal("25.00"), 10, 3));
        produtoRepository.save(new Produto("Toalha de academia", Setor.LOJA, new BigDecimal("35.00"), 6, 2));
        produtoRepository.save(new Produto("Luva de treino", Setor.LOJA, new BigDecimal("49.90"), 4, 2));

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

        Agendamento agendamentoAna = new Agendamento(ana, pilatesManha, agora);
        agendamentoAna.confirmar(BigDecimal.ZERO, agora);
        agendamentoRepository.save(agendamentoAna);

        agendamentoRepository.save(new Agendamento(bruno, spinningManha, agora));

        // Venda de exemplo na lanchonete: a Ana levou 2 águas e 1 barra de proteína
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
