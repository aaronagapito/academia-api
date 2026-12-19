package br.com.aaron.academia.service;

import br.com.aaron.academia.dto.BalancoResponse;
import br.com.aaron.academia.model.Agendamento;
import br.com.aaron.academia.model.CategoriaLancamento;
import br.com.aaron.academia.model.ItemVenda;
import br.com.aaron.academia.model.Lancamento;
import br.com.aaron.academia.model.Setor;
import br.com.aaron.academia.model.StatusVenda;
import br.com.aaron.academia.model.TipoLancamento;
import br.com.aaron.academia.model.Venda;
import br.com.aaron.academia.repository.AgendamentoRepository;
import br.com.aaron.academia.repository.LancamentoRepository;
import br.com.aaron.academia.repository.VendaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Monta o balanço mensal juntando todas as fontes de dinheiro do sistema:
 * - mensalidades, outras receitas e despesas (lançamentos);
 * - pagamentos e reembolsos de agendamentos;
 * - vendas da lanchonete e da loja.
 */
@Service
public class BalancoService {

    private final LancamentoRepository lancamentoRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final VendaRepository vendaRepository;

    public BalancoService(LancamentoRepository lancamentoRepository,
                          AgendamentoRepository agendamentoRepository,
                          VendaRepository vendaRepository) {
        this.lancamentoRepository = lancamentoRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.vendaRepository = vendaRepository;
    }

    @Transactional(readOnly = true)
    public BalancoResponse gerar(YearMonth mes) {
        LocalDateTime inicio = mes.atDay(1).atStartOfDay();
        LocalDateTime fim = mes.plusMonths(1).atDay(1).atStartOfDay();

        // 1. Lançamentos: mensalidades, outras receitas e despesas por categoria
        BigDecimal mensalidades = BigDecimal.ZERO;
        BigDecimal outrasReceitas = BigDecimal.ZERO;
        Map<CategoriaLancamento, BigDecimal> despesasPorCategoria = new LinkedHashMap<>();
        BigDecimal totalDespesas = BigDecimal.ZERO;

        for (Lancamento lancamento : lancamentoRepository.findByDataBetweenOrderByDataAscIdAsc(mes.atDay(1), mes.atEndOfMonth())) {
            if (lancamento.getCategoria() == CategoriaLancamento.MENSALIDADE) {
                mensalidades = mensalidades.add(lancamento.getValor());
            } else if (lancamento.getTipo() == TipoLancamento.RECEITA) {
                outrasReceitas = outrasReceitas.add(lancamento.getValor());
            } else {
                BigDecimal somaDaCategoria = despesasPorCategoria.getOrDefault(lancamento.getCategoria(), BigDecimal.ZERO);
                despesasPorCategoria.put(lancamento.getCategoria(), somaDaCategoria.add(lancamento.getValor()));
                totalDespesas = totalDespesas.add(lancamento.getValor());
            }
        }

        // 2. Agendamentos: o pagamento conta no mês da confirmação,
        //    e o reembolso é descontado no mês do cancelamento
        BigDecimal agendamentos = BigDecimal.ZERO;
        for (Agendamento agendamento : agendamentoRepository.findByDataHoraConfirmacaoBetween(inicio, fim)) {
            agendamentos = agendamentos.add(agendamento.getValorPago());
        }
        BigDecimal reembolsos = BigDecimal.ZERO;
        for (Agendamento agendamento : agendamentoRepository.findByDataHoraCancelamentoBetween(inicio, fim)) {
            reembolsos = reembolsos.add(agendamento.getValorReembolso());
        }

        // 3. Vendas concluídas, separadas por setor
        BigDecimal vendasLanchonete = BigDecimal.ZERO;
        BigDecimal vendasLoja = BigDecimal.ZERO;
        for (Venda venda : vendaRepository.findByStatusAndDataHoraBetween(StatusVenda.CONCLUIDA, inicio, fim)) {
            for (ItemVenda item : venda.getItens()) {
                if (item.getProduto().getSetor() == Setor.LANCHONETE) {
                    vendasLanchonete = vendasLanchonete.add(item.getSubtotal());
                } else {
                    vendasLoja = vendasLoja.add(item.getSubtotal());
                }
            }
        }

        BigDecimal totalReceitas = mensalidades
                .add(agendamentos)
                .subtract(reembolsos)
                .add(vendasLanchonete)
                .add(vendasLoja)
                .add(outrasReceitas);

        BigDecimal resultado = totalReceitas.subtract(totalDespesas);

        String situacao;
        if (resultado.compareTo(BigDecimal.ZERO) > 0) {
            situacao = "LUCRO";
        } else if (resultado.compareTo(BigDecimal.ZERO) < 0) {
            situacao = "PREJUIZO";
        } else {
            situacao = "EQUILIBRIO";
        }

        BalancoResponse.Receitas receitas = new BalancoResponse.Receitas(
                mensalidades, agendamentos, reembolsos, vendasLanchonete, vendasLoja, outrasReceitas, totalReceitas);
        BalancoResponse.Despesas despesas = new BalancoResponse.Despesas(despesasPorCategoria, totalDespesas);

        return new BalancoResponse(mes.toString(), receitas, despesas, resultado, situacao);
    }
}
