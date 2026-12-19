package br.com.aaron.academia.repository;

import br.com.aaron.academia.model.StatusVenda;
import br.com.aaron.academia.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface VendaRepository extends JpaRepository<Venda, Long> {

    List<Venda> findAllByOrderByDataHoraDesc();

    List<Venda> findByDataHoraBetweenOrderByDataHoraDesc(LocalDateTime inicio, LocalDateTime fim);

    // Para o balanço: só as vendas concluídas (as canceladas não geram receita)
    List<Venda> findByStatusAndDataHoraBetween(StatusVenda status, LocalDateTime inicio, LocalDateTime fim);
}
