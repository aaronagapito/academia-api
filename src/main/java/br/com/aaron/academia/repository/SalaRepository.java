package br.com.aaron.academia.repository;

import br.com.aaron.academia.model.Sala;
import br.com.aaron.academia.model.TipoSala;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SalaRepository extends JpaRepository<Sala, Long> {

    Optional<Sala> findByTipo(TipoSala tipo);

    List<Sala> findAllByOrderByIdAsc();
}
