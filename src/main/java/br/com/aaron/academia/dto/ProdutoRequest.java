package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.Setor;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Dados para cadastrar ou alterar um produto.
 * O estoque inicial só é informado no cadastro; depois, muda pelas vendas e reposições.
 */
public record ProdutoRequest(

        @NotBlank(message = "O nome é obrigatório")
        String nome,

        @NotNull(message = "O setor é obrigatório (LANCHONETE ou LOJA)")
        Setor setor,

        @NotNull(message = "O preço é obrigatório")
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
        BigDecimal preco,

        @Min(value = 0, message = "O estoque inicial não pode ser negativo")
        Integer quantidadeEstoque,

        @NotNull(message = "O estoque mínimo é obrigatório")
        @Min(value = 0, message = "O estoque mínimo não pode ser negativo")
        Integer estoqueMinimo
) {
}
