package br.com.aaron.academia.service;

import br.com.aaron.academia.dto.RelatorioProdutosResponse;
import br.com.aaron.academia.dto.RelatorioProdutosResponse.ProdutoVendido;
import br.com.aaron.academia.exception.RegraDeNegocioException;
import br.com.aaron.academia.model.ItemVenda;
import br.com.aaron.academia.model.Produto;
import br.com.aaron.academia.model.StatusVenda;
import br.com.aaron.academia.model.Venda;
import br.com.aaron.academia.repository.VendaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Ranking dos produtos mais vendidos no mês.
 *
 * Considera só as vendas concluídas (as canceladas devolveram os produtos ao estoque).
 * A receita usa o preço registrado no momento da venda, e não o preço atual do produto.
 * Ordem: maior quantidade; em caso de empate, maior receita; depois, nome.
 */
@Service
public class RelatorioProdutosService {

    public static final int LIMITE_MAXIMO = 50;

    private final VendaRepository vendaRepository;

    public RelatorioProdutosService(VendaRepository vendaRepository) {
        this.vendaRepository = vendaRepository;
    }

    @Transactional(readOnly = true)
    public RelatorioProdutosResponse gerar(YearMonth mes, int limite) {
        if (limite < 1 || limite > LIMITE_MAXIMO) {
            throw new RegraDeNegocioException("O limite do ranking deve estar entre 1 e " + LIMITE_MAXIMO);
        }
        LocalDateTime inicio = mes.atDay(1).atStartOfDay();
        LocalDateTime fim = mes.plusMonths(1).atDay(1).atStartOfDay();

        // Soma quantidade e receita de cada produto (a chave é o id do produto)
        Map<Long, Produto> produtos = new LinkedHashMap<>();
        Map<Long, Long> quantidades = new LinkedHashMap<>();
        Map<Long, BigDecimal> receitas = new LinkedHashMap<>();
        long totalItens = 0;
        BigDecimal receitaTotal = BigDecimal.ZERO;

        for (Venda venda : vendaRepository.findByStatusAndDataHoraBetween(StatusVenda.CONCLUIDA, inicio, fim)) {
            for (ItemVenda item : venda.getItens()) {
                Long id = item.getProduto().getId();
                produtos.put(id, item.getProduto());
                quantidades.put(id, quantidades.getOrDefault(id, 0L) + item.getQuantidade());
                receitas.put(id, receitas.getOrDefault(id, BigDecimal.ZERO).add(item.getSubtotal()));
                totalItens += item.getQuantidade();
                receitaTotal = receitaTotal.add(item.getSubtotal());
            }
        }

        // Ordena os ids dos produtos pelo critério do ranking
        List<Long> ids = new ArrayList<>(produtos.keySet());
        ids.sort(Comparator
                .comparing((Long id) -> quantidades.get(id)).reversed()
                .thenComparing((Long id) -> receitas.get(id), Comparator.reverseOrder())
                .thenComparing((Long id) -> produtos.get(id).getNome()));

        List<ProdutoVendido> ranking = new ArrayList<>();
        for (int i = 0; i < ids.size() && i < limite; i++) {
            Long id = ids.get(i);
            Produto produto = produtos.get(id);
            ranking.add(new ProdutoVendido(i + 1, id, produto.getNome(), produto.getSetor(),
                    quantidades.get(id), receitas.get(id)));
        }

        return new RelatorioProdutosResponse(mes.toString(), ranking, totalItens, receitaTotal);
    }
}
