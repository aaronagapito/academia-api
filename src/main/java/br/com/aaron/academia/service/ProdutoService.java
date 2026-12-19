package br.com.aaron.academia.service;

import br.com.aaron.academia.dto.ProdutoRequest;
import br.com.aaron.academia.dto.ProdutoResponse;
import br.com.aaron.academia.exception.RecursoNaoEncontradoException;
import br.com.aaron.academia.model.Produto;
import br.com.aaron.academia.model.Setor;
import br.com.aaron.academia.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Regras dos produtos da lanchonete e da loja.
 */
@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    /**
     * Lista os produtos ativos.
     * - "setor" filtra por LANCHONETE ou LOJA.
     * - "abaixoDoMinimo = true" mostra só o que precisa de reposição.
     */
    public List<ProdutoResponse> listar(Setor setor, boolean abaixoDoMinimo) {
        List<Produto> produtos;
        if (setor != null) {
            produtos = repository.findBySetorAndAtivoTrueOrderByNomeAsc(setor);
        } else {
            produtos = repository.findByAtivoTrueOrderByNomeAsc();
        }

        List<ProdutoResponse> resposta = new ArrayList<>();
        for (Produto produto : produtos) {
            if (!abaixoDoMinimo || produto.isAbaixoDoMinimo()) {
                resposta.add(ProdutoResponse.de(produto));
            }
        }
        return resposta;
    }

    public ProdutoResponse buscarPorId(Long id) {
        return ProdutoResponse.de(encontrar(id));
    }

    @Transactional
    public ProdutoResponse cadastrar(ProdutoRequest dados) {
        int estoqueInicial = 0;
        if (dados.quantidadeEstoque() != null) {
            estoqueInicial = dados.quantidadeEstoque();
        }
        Produto produto = new Produto(dados.nome(), dados.setor(), dados.preco(), estoqueInicial, dados.estoqueMinimo());
        return ProdutoResponse.de(repository.save(produto));
    }

    /**
     * Altera nome, setor, preço e estoque mínimo.
     * A quantidade em estoque não muda aqui: ela só muda por vendas e reposições,
     * para que todo movimento de estoque tenha uma origem registrada.
     */
    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest dados) {
        Produto produto = encontrar(id);
        produto.setNome(dados.nome());
        produto.setSetor(dados.setor());
        produto.setPreco(dados.preco());
        produto.setEstoqueMinimo(dados.estoqueMinimo());
        return ProdutoResponse.de(repository.save(produto));
    }

    @Transactional
    public ProdutoResponse reporEstoque(Long id, int quantidade) {
        Produto produto = encontrar(id);
        produto.reporEstoque(quantidade);
        return ProdutoResponse.de(repository.save(produto));
    }

    /**
     * Desativa o produto em vez de apagar, para não perder o histórico das vendas.
     */
    @Transactional
    public void desativar(Long id) {
        Produto produto = encontrar(id);
        produto.setAtivo(false);
        repository.save(produto);
    }

    private Produto encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto " + id + " não encontrado"));
    }
}
