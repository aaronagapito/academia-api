package br.com.aaron.academia.model;

import java.util.List;

/**
 * Situações pelas quais um agendamento pode passar.
 *
 * PRELIMINAR -> CONFIRMADO -> CANCELADO_COM_REEMBOLSO ou CANCELADO_SEM_REEMBOLSO
 * PRELIMINAR -> CANCELADO_SEM_REEMBOLSO
 */
public enum StatusAgendamento {
    PRELIMINAR,
    CONFIRMADO,
    CANCELADO_COM_REEMBOLSO,
    CANCELADO_SEM_REEMBOLSO;

    // Situações que ocupam uma vaga na aula
    public static final List<StatusAgendamento> ATIVOS = List.of(PRELIMINAR, CONFIRMADO);

    public boolean isAtivo() {
        return this == PRELIMINAR || this == CONFIRMADO;
    }
}
