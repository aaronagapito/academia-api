package br.com.aaron.academia.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Lançamento financeiro registrado manualmente: despesas da academia,
 * mensalidades e outras receitas.
 *
 * As receitas de agendamentos e de vendas não viram lançamentos:
 * o balanço as calcula direto a partir dos próprios registros,
 * para que o mesmo dinheiro nunca seja contado duas vezes.
 */
@Entity
@Table(name = "lancamentos")
public class Lancamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriaLancamento categoria;

    @Column(nullable = false, length = 200)
    private String descricao;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private LocalDate data;

    // Preenchidos apenas nas mensalidades
    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @Column(length = 7) // formato "2026-12"
    private String mesReferencia;

    public Lancamento() {
    }

    public Lancamento(CategoriaLancamento categoria, String descricao, BigDecimal valor, LocalDate data) {
        this.categoria = categoria;
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
    }

    // Cria o lançamento de uma mensalidade paga
    public static Lancamento mensalidade(Cliente cliente, String mesReferencia, BigDecimal valor, LocalDate data) {
        Lancamento lancamento = new Lancamento(CategoriaLancamento.MENSALIDADE,
                "Mensalidade " + mesReferencia + " - " + cliente.getNome(), valor, data);
        lancamento.cliente = cliente;
        lancamento.mesReferencia = mesReferencia;
        return lancamento;
    }

    public TipoLancamento getTipo() {
        return categoria.getTipo();
    }

    public Long getId() {
        return id;
    }

    public CategoriaLancamento getCategoria() {
        return categoria;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getData() {
        return data;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getMesReferencia() {
        return mesReferencia;
    }
}
