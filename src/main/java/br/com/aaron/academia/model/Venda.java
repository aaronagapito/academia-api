package br.com.aaron.academia.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Venda da lanchonete ou da loja.
 * O cliente é opcional, porque muitos compradores são turistas sem cadastro.
 */
@Entity
@Table(name = "vendas")
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "cliente_id") // pode ficar vazio
    private Cliente cliente;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FormaPagamento formaPagamento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusVenda status = StatusVenda.CONCLUIDA;

    private LocalDateTime dataHoraCancelamento;

    // cascade = ALL: ao salvar a venda, os itens são salvos junto
    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL)
    private List<ItemVenda> itens = new ArrayList<>();

    public Venda() {
    }

    public Venda(Cliente cliente, FormaPagamento formaPagamento, LocalDateTime agora) {
        this.cliente = cliente;
        this.formaPagamento = formaPagamento;
        this.dataHora = agora;
    }

    /**
     * Adiciona um produto à venda e já tira as unidades do estoque.
     */
    public void adicionarItem(Produto produto, int quantidade) {
        produto.baixarEstoque(quantidade);
        itens.add(new ItemVenda(this, produto, quantidade));
    }

    /**
     * Cancela a venda e devolve as unidades ao estoque.
     */
    public void cancelar(LocalDateTime agora) {
        if (status == StatusVenda.CANCELADA) {
            throw new IllegalStateException("A venda " + id + " já está cancelada");
        }
        for (ItemVenda item : itens) {
            item.getProduto().reporEstoque(item.getQuantidade());
        }
        status = StatusVenda.CANCELADA;
        dataHoraCancelamento = agora;
    }

    // O total é sempre calculado a partir dos itens, nunca digitado
    public BigDecimal getValorTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemVenda item : itens) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public Long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public StatusVenda getStatus() {
        return status;
    }

    public LocalDateTime getDataHoraCancelamento() {
        return dataHoraCancelamento;
    }

    public List<ItemVenda> getItens() {
        return itens;
    }
}
