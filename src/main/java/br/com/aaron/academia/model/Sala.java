package br.com.aaron.academia.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Sala de atividades da academia.
 * As quatro salas são fixas: são criadas ao iniciar a aplicação
 * e não podem ser cadastradas nem removidas pela API.
 */
@Entity
@Table(name = "salas")
public class Sala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true) // só existe uma sala de cada tipo
    private TipoSala tipo;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private int capacidade; // quantas pessoas cabem em uma aula desta sala

    public Sala() {
    }

    public Long getId() {
        return id;
    }

    public TipoSala getTipo() {
        return tipo;
    }

    public String getNome() {
        return nome;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public void setCapacidade(int capacidade) {
        this.capacidade = capacidade;
    }
}
