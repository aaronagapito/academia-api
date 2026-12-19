package br.com.aaron.academia.repository;

import br.com.aaron.academia.model.Produto;
import br.com.aaron.academia.model.Setor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findByAtivoTrueOrderByNomeAsc();

    List<Produto> findBySetorAndAtivoTrueOrderByNomeAsc(Setor setor);
}
