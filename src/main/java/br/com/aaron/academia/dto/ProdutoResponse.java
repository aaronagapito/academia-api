package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.Produto;
import br.com.aaron.academia.model.Setor;

import java.math.BigDecimal;

public record ProdutoResponse(
        Long id,
        String nome,
        Setor setor,
        BigDecimal preco,
        int quantidadeEstoque,
        int estoqueMinimo,
        boolean abaixoDoMinimo,
        boolean ativo
) {

    public static ProdutoResponse de(Produto produto) {
        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getSetor(),
                produto.getPreco(),
                produto.getQuantidadeEstoque(),
                produto.getEstoqueMinimo(),
                produto.isAbaixoDoMinimo(),
                produto.isAtivo()
        );
    }
}
