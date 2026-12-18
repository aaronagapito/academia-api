package br.com.aaron.academia.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Aula marcada em uma sala, em um dia e horário.
 * Ex.: Pilates, 20/12 às 07:00, 60 minutos, com a instrutora Júlia.
 */
@Entity
@Table(name = "aulas")
public class Aula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Muitas aulas acontecem na mesma sala
    @ManyToOne(optional = false)
    @JoinColumn(name = "sala_id")
    private Sala sala;

    @Column(nullable = false)
    private LocalDateTime dataHoraInicio;

    @Column(nullable = false)
    private int duracaoMinutos;

    @Column(nullable = false)
    private String instrutor;

    @Column(nullable = false)
    private boolean ativa = true; // false quando a aula é cancelada

    public Aula() {
    }

    public Aula(Sala sala, LocalDateTime dataHoraInicio, int duracaoMinutos, String instrutor) {
        this.sala = sala;
        this.dataHoraInicio = dataHoraInicio;
        this.duracaoMinutos = duracaoMinutos;
        this.instrutor = instrutor;
    }

    // Horário em que a aula termina (início + duração)
    public LocalDateTime getDataHoraFim() {
        return dataHoraInicio.plusMinutes(duracaoMinutos);
    }

    /**
     * Diz se esta aula ocupa a sala em algum momento entre "inicio" e "fim".
     * Dois horários se chocam quando um começa antes do outro terminar.
     */
    public boolean temConflitoCom(LocalDateTime inicio, LocalDateTime fim) {
        return inicio.isBefore(getDataHoraFim()) && fim.isAfter(dataHoraInicio);
    }

    public Long getId() {
        return id;
    }

    public Sala getSala() {
        return sala;
    }

    public void setSala(Sala sala) {
        this.sala = sala;
    }

    public LocalDateTime getDataHoraInicio() {
        return dataHoraInicio;
    }

    public void setDataHoraInicio(LocalDateTime dataHoraInicio) {
        this.dataHoraInicio = dataHoraInicio;
    }

    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public void setDuracaoMinutos(int duracaoMinutos) {
        this.duracaoMinutos = duracaoMinutos;
    }

    public String getInstrutor() {
        return instrutor;
    }

    public void setInstrutor(String instrutor) {
        this.instrutor = instrutor;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public void setAtiva(boolean ativa) {
        this.ativa = ativa;
    }
}
