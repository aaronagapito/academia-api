package br.com.aaron.academia.repository;

import br.com.aaron.academia.model.Aula;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Os nomes dos métodos viram consultas no banco automaticamente.
 * Ex.: findBySalaIdAndAtivaTrue... = "aulas ativas da sala X entre duas datas".
 */
public interface AulaRepository extends JpaRepository<Aula, Long> {

    List<Aula> findByAtivaTrueAndDataHoraInicioBetweenOrderByDataHoraInicioAsc(
            LocalDateTime inicio, LocalDateTime fim);

    List<Aula> findBySalaIdAndAtivaTrueAndDataHoraInicioBetweenOrderByDataHoraInicioAsc(
            Long salaId, LocalDateTime inicio, LocalDateTime fim);
}
