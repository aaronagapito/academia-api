package br.com.aaron.academia.repository;

import br.com.aaron.academia.model.CategoriaLancamento;
import br.com.aaron.academia.model.Lancamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LancamentoRepository extends JpaRepository<Lancamento, Long> {

    List<Lancamento> findByDataBetweenOrderByDataAscIdAsc(LocalDate inicio, LocalDate fim);

    boolean existsByClienteIdAndMesReferenciaAndCategoria(Long clienteId, String mesReferencia, CategoriaLancamento categoria);

    List<Lancamento> findByCategoriaAndMesReferencia(CategoriaLancamento categoria, String mesReferencia);
}
