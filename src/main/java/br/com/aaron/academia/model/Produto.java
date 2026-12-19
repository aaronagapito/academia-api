package br.com.aaron.academia.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Produto vendido na lanchonete ou na loja da academia.
 * A própria classe controla o estoque: ninguém consegue deixá-lo negativo.
 */
@Entity
@Table(name = "produtos")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Setor setor;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(nullable = false)
    private int quantidadeEstoque;

    // Abaixo desta quantidade, o produto aparece no alerta de reposição
    @Column(nullable = false)
    private int estoqueMinimo;

    @Column(nullable = false)
    private boolean ativo = true;

    public Produto() {
    }

    public Produto(String nome, Setor setor, BigDecimal preco, int quantidadeEstoque, int estoqueMinimo) {
        this.nome = nome;
        this.setor = setor;
        this.preco = preco;
        this.quantidadeEstoque = quantidadeEstoque;
        this.estoqueMinimo = estoqueMinimo;
    }

    // Tira do estoque (usado na venda)
    public void baixarEstoque(int quantidade) {
        if (quantidade > quantidadeEstoque) {
            throw new IllegalStateException("Estoque insuficiente de " + nome
                    + ": pedido " + quantidade + ", disponível " + quantidadeEstoque);
        }
        quantidadeEstoque = quantidadeEstoque - quantidade;
    }

    // Coloca no estoque (usado na reposição e no cancelamento de venda)
    public void reporEstoque(int quantidade) {
        quantidadeEstoque = quantidadeEstoque + quantidade;
    }

    public boolean isAbaixoDoMinimo() {
        return quantidadeEstoque < estoqueMinimo;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Setor getSetor() {
        return setor;
    }

    public void setSetor(Setor setor) {
        this.setor = setor;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public int getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(int estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
