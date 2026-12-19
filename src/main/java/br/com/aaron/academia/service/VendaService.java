package br.com.aaron.academia.service;

import br.com.aaron.academia.dto.ItemVendaRequest;
import br.com.aaron.academia.dto.VendaRequest;
import br.com.aaron.academia.dto.VendaResponse;
import br.com.aaron.academia.exception.RecursoNaoEncontradoException;
import br.com.aaron.academia.exception.RegraDeNegocioException;
import br.com.aaron.academia.model.Cliente;
import br.com.aaron.academia.model.Produto;
import br.com.aaron.academia.model.Venda;
import br.com.aaron.academia.repository.ClienteRepository;
import br.com.aaron.academia.repository.ProdutoRepository;
import br.com.aaron.academia.repository.VendaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Regras das vendas da lanchonete e da loja.
 */
@Service
public class VendaService {

    private final VendaRepository repository;
    private final ProdutoRepository produtoRepository;
    private final ClienteRepository clienteRepository;

    public VendaService(VendaRepository repository, ProdutoRepository produtoRepository, ClienteRepository clienteRepository) {
        this.repository = repository;
        this.produtoRepository = produtoRepository;
        this.clienteRepository = clienteRepository;
    }

    // Se "data" for informada, mostra só as vendas daquele dia.
    // readOnly = true: consulta sem alterações; mantém a conexão aberta para carregar os itens.
    @Transactional(readOnly = true)
    public List<VendaResponse> listar(LocalDate data) {
        List<Venda> vendas;
        if (data != null) {
            vendas = repository.findByDataHoraBetweenOrderByDataHoraDesc(data.atStartOfDay(), data.plusDays(1).atStartOfDay());
        } else {
            vendas = repository.findAllByOrderByDataHoraDesc();
        }

        List<VendaResponse> resposta = new ArrayList<>();
        for (Venda venda : vendas) {
            resposta.add(VendaResponse.de(venda));
        }
        return resposta;
    }

    @Transactional(readOnly = true)
    public VendaResponse buscarPorId(Long id) {
        return VendaResponse.de(encontrar(id));
    }

    /**
     * Registra uma venda.
     * Se qualquer item falhar (produto inexistente, inativo ou sem estoque),
     * a venda inteira é recusada e nenhum estoque é alterado (@Transactional).
     */
    @Transactional
    public VendaResponse vender(VendaRequest dados) {
        Cliente cliente = null;
        if (dados.clienteId() != null) {
            cliente = clienteRepository.findById(dados.clienteId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente " + dados.clienteId() + " não encontrado"));
            if (!cliente.isAtivo()) {
                throw new RegraDeNegocioException("O cliente " + cliente.getNome() + " está desativado");
            }
        }

        // Junta itens repetidos: dois pedidos de "água" viram um só com a soma das quantidades
        Map<Long, Integer> quantidadePorProduto = new LinkedHashMap<>();
        for (ItemVendaRequest item : dados.itens()) {
            int quantidadeAnterior = quantidadePorProduto.getOrDefault(item.produtoId(), 0);
            quantidadePorProduto.put(item.produtoId(), quantidadeAnterior + item.quantidade());
        }

        Venda venda = new Venda(cliente, dados.formaPagamento(), LocalDateTime.now());

        for (Map.Entry<Long, Integer> pedido : quantidadePorProduto.entrySet()) {
            Long produtoId = pedido.getKey();
            int quantidade = pedido.getValue();

            Produto produto = produtoRepository.findById(produtoId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Produto " + produtoId + " não encontrado"));
            if (!produto.isAtivo()) {
                throw new RegraDeNegocioException("O produto " + produto.getNome() + " não está mais à venda");
            }

            try {
                venda.adicionarItem(produto, quantidade); // já baixa o estoque
            } catch (IllegalStateException erro) {
                throw new RegraDeNegocioException(erro.getMessage());
            }
        }

        return VendaResponse.de(repository.save(venda));
    }

    /**
     * Cancela a venda e devolve os produtos ao estoque.
     */
    @Transactional
    public VendaResponse cancelar(Long id) {
        Venda venda = encontrar(id);
        try {
            venda.cancelar(LocalDateTime.now());
        } catch (IllegalStateException erro) {
            throw new RegraDeNegocioException(erro.getMessage());
        }
        return VendaResponse.de(repository.save(venda));
    }

    private Venda encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda " + id + " não encontrada"));
    }
}
