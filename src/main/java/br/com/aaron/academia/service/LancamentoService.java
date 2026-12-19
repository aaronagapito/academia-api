package br.com.aaron.academia.service;

import br.com.aaron.academia.dto.ClienteResponse;
import br.com.aaron.academia.dto.LancamentoRequest;
import br.com.aaron.academia.dto.LancamentoResponse;
import br.com.aaron.academia.dto.MensalidadeRequest;
import br.com.aaron.academia.exception.RecursoNaoEncontradoException;
import br.com.aaron.academia.exception.RegraDeNegocioException;
import br.com.aaron.academia.model.CategoriaLancamento;
import br.com.aaron.academia.model.Cliente;
import br.com.aaron.academia.model.Lancamento;
import br.com.aaron.academia.model.TipoLancamento;
import br.com.aaron.academia.model.TipoPlano;
import br.com.aaron.academia.repository.ClienteRepository;
import br.com.aaron.academia.repository.LancamentoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Regras dos lançamentos financeiros: despesas, outras receitas e mensalidades.
 */
@Service
public class LancamentoService {

    private final LancamentoRepository repository;
    private final ClienteRepository clienteRepository;

    // Valor da mensalidade, definido no application.properties
    private final BigDecimal valorMensalidade;

    public LancamentoService(LancamentoRepository repository,
                             ClienteRepository clienteRepository,
                             @Value("${academia.valor-mensalidade}") BigDecimal valorMensalidade) {
        this.repository = repository;
        this.clienteRepository = clienteRepository;
        this.valorMensalidade = valorMensalidade;
    }

    /**
     * Lista os lançamentos de um mês. "tipo" (RECEITA ou DESPESA) é opcional.
     */
    public List<LancamentoResponse> listar(YearMonth mes, TipoLancamento tipo) {
        List<LancamentoResponse> resposta = new ArrayList<>();
        for (Lancamento lancamento : repository.findByDataBetweenOrderByDataAscIdAsc(mes.atDay(1), mes.atEndOfMonth())) {
            if (tipo == null || lancamento.getTipo() == tipo) {
                resposta.add(LancamentoResponse.de(lancamento));
            }
        }
        return resposta;
    }

    /**
     * Registra uma despesa ou outra receita.
     */
    @Transactional
    public LancamentoResponse lancar(LancamentoRequest dados) {
        if (dados.categoria() == CategoriaLancamento.MENSALIDADE) {
            throw new RegraDeNegocioException("Mensalidades devem ser registradas em /mensalidades, informando o cliente");
        }
        verificarMesAberto(dados.data());

        Lancamento lancamento = new Lancamento(dados.categoria(), dados.descricao(), dados.valor(), dados.data());
        return LancamentoResponse.de(repository.save(lancamento));
    }

    /**
     * Registra o pagamento da mensalidade de um cliente do plano mensal.
     */
    @Transactional
    public LancamentoResponse pagarMensalidade(MensalidadeRequest dados) {
        Cliente cliente = clienteRepository.findById(dados.clienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente " + dados.clienteId() + " não encontrado"));

        if (!cliente.isAtivo()) {
            throw new RegraDeNegocioException("O cliente " + cliente.getNome() + " está desativado");
        }
        if (cliente.getPlano() != TipoPlano.MENSAL) {
            throw new RegraDeNegocioException("O cliente " + cliente.getNome()
                    + " é do plano diária e não paga mensalidade");
        }
        if (repository.existsByClienteIdAndMesReferenciaAndCategoria(cliente.getId(), dados.mesReferencia(), CategoriaLancamento.MENSALIDADE)) {
            throw new RegraDeNegocioException("A mensalidade de " + dados.mesReferencia() + " do cliente "
                    + cliente.getNome() + " já foi paga");
        }

        Lancamento mensalidade = Lancamento.mensalidade(cliente, dados.mesReferencia(), valorMensalidade, LocalDate.now());
        return LancamentoResponse.de(repository.save(mensalidade));
    }

    /**
     * Clientes do plano mensal, ativos, que ainda não pagaram a mensalidade do mês.
     */
    public List<ClienteResponse> listarMensalidadesPendentes(YearMonth mes) {
        Set<Long> quemPagou = new HashSet<>();
        for (Lancamento pago : repository.findByCategoriaAndMesReferencia(CategoriaLancamento.MENSALIDADE, mes.toString())) {
            quemPagou.add(pago.getCliente().getId());
        }

        List<ClienteResponse> pendentes = new ArrayList<>();
        for (Cliente cliente : clienteRepository.findByAtivoTrueAndPlanoOrderByNomeAsc(TipoPlano.MENSAL)) {
            if (!quemPagou.contains(cliente.getId())) {
                pendentes.add(ClienteResponse.de(cliente));
            }
        }
        return pendentes;
    }

    /**
     * Exclui um lançamento feito por engano. Só vale para o mês atual.
     */
    @Transactional
    public void excluir(Long id) {
        Lancamento lancamento = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Lançamento " + id + " não encontrado"));
        verificarMesAberto(lancamento.getData());
        repository.delete(lancamento);
    }

    // Também é usado pelo ProdutoService para lançar o custo de uma reposição de estoque
    @Transactional
    public void lancarCompraDeEstoque(String descricao, BigDecimal valor) {
        repository.save(new Lancamento(CategoriaLancamento.COMPRA_ESTOQUE, descricao, valor, LocalDate.now()));
    }

    /**
     * Regra: meses anteriores ficam fechados. Só é possível lançar
     * ou excluir lançamentos com data no mês atual, para que um balanço
     * já apresentado não mude depois.
     */
    private void verificarMesAberto(LocalDate data) {
        if (!YearMonth.from(data).equals(YearMonth.now())) {
            throw new RegraDeNegocioException("O mês " + YearMonth.from(data)
                    + " está fechado. Só é possível alterar lançamentos do mês atual (" + YearMonth.now() + ")");
        }
    }
}
