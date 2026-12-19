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
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Reserva de um cliente em uma aula.
 *
 * O agendamento nasce PRELIMINAR (a vaga fica guardada), passa a CONFIRMADO
 * quando o pagamento é registrado e pode ser cancelado. As regras de cada
 * mudança de situação ficam aqui, na própria entidade.
 */
@Entity
@Table(name = "agendamentos")
public class Agendamento {

    // Antecedência mínima para o cliente ter direito a reembolso
    public static final int DIAS_PARA_REEMBOLSO = 3;

    // Percentual devolvido quando o cliente cancela com antecedência
    public static final BigDecimal PERCENTUAL_REEMBOLSO = new BigDecimal("0.50");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aula_id")
    private Aula aula;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusAgendamento status;

    @Column(nullable = false)
    private LocalDateTime dataHoraCriacao;

    private LocalDateTime dataHoraConfirmacao;

    private LocalDateTime dataHoraCancelamento;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorPago = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorReembolso = BigDecimal.ZERO;

    public Agendamento() {
    }

    public Agendamento(Cliente cliente, Aula aula, LocalDateTime agora) {
        this.cliente = cliente;
        this.aula = aula;
        this.status = StatusAgendamento.PRELIMINAR;
        this.dataHoraCriacao = agora;
    }

    /**
     * Confirma o agendamento e registra o valor pago.
     * Só é possível confirmar um agendamento preliminar de uma aula que ainda não começou.
     */
    public void confirmar(BigDecimal valor, LocalDateTime agora) {
        if (status != StatusAgendamento.PRELIMINAR) {
            throw new IllegalStateException("Só é possível confirmar um agendamento preliminar (situação atual: " + status + ")");
        }
        if (!aula.getDataHoraInicio().isAfter(agora)) {
            throw new IllegalStateException("A aula já começou; o agendamento não pode mais ser confirmado");
        }
        this.status = StatusAgendamento.CONFIRMADO;
        this.valorPago = valor;
        this.dataHoraConfirmacao = agora;
    }

    /**
     * Cancelamento pedido pelo cliente.
     * - Preliminar: cancelado sem cobrança (nada foi pago).
     * - Confirmado com pelo menos 3 dias de antecedência: devolve 50% do valor pago.
     * - Confirmado com menos de 3 dias: sem reembolso.
     */
    public void cancelarPeloCliente(LocalDateTime agora) {
        verificarSePodeCancelar(agora);

        boolean temAntecedencia = !agora.plusDays(DIAS_PARA_REEMBOLSO).isAfter(aula.getDataHoraInicio());

        if (status == StatusAgendamento.CONFIRMADO && temAntecedencia) {
            this.valorReembolso = valorPago.multiply(PERCENTUAL_REEMBOLSO).setScale(2, RoundingMode.HALF_UP);
        }
        finalizarCancelamento(agora);
    }

    /**
     * Cancelamento feito pela academia (quando a aula é cancelada).
     * Como o cliente não teve culpa, quem já pagou recebe o valor integral de volta.
     */
    public void cancelarPelaAcademia(LocalDateTime agora) {
        if (status == StatusAgendamento.CONFIRMADO) {
            this.valorReembolso = valorPago;
        }
        finalizarCancelamento(agora);
    }

    // "Com reembolso" só quando há dinheiro a devolver (plano mensal paga R$ 0,00 por aula)
    private void finalizarCancelamento(LocalDateTime agora) {
        if (valorReembolso.compareTo(BigDecimal.ZERO) > 0) {
            this.status = StatusAgendamento.CANCELADO_COM_REEMBOLSO;
        } else {
            this.status = StatusAgendamento.CANCELADO_SEM_REEMBOLSO;
        }
        this.dataHoraCancelamento = agora;
    }

    private void verificarSePodeCancelar(LocalDateTime agora) {
        if (!status.isAtivo()) {
            throw new IllegalStateException("O agendamento já está cancelado");
        }
        if (!aula.getDataHoraInicio().isAfter(agora)) {
            throw new IllegalStateException("A aula já começou; o agendamento não pode mais ser cancelado");
        }
    }

    public Long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Aula getAula() {
        return aula;
    }

    public StatusAgendamento getStatus() {
        return status;
    }

    public LocalDateTime getDataHoraCriacao() {
        return dataHoraCriacao;
    }

    public LocalDateTime getDataHoraConfirmacao() {
        return dataHoraConfirmacao;
    }

    public LocalDateTime getDataHoraCancelamento() {
        return dataHoraCancelamento;
    }

    public BigDecimal getValorPago() {
        return valorPago;
    }

    public BigDecimal getValorReembolso() {
        return valorReembolso;
    }
}
