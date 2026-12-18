package br.com.aaron.academia.service;

import br.com.aaron.academia.dto.SalaResponse;
import br.com.aaron.academia.exception.RecursoNaoEncontradoException;
import br.com.aaron.academia.model.Sala;
import br.com.aaron.academia.repository.SalaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Regras das salas.
 * As salas são fixas: só é possível consultá-las e ajustar a capacidade.
 */
@Service
public class SalaService {

    private final SalaRepository repository;

    public SalaService(SalaRepository repository) {
        this.repository = repository;
    }

    public List<SalaResponse> listar() {
        List<SalaResponse> resposta = new ArrayList<>();
        for (Sala sala : repository.findAllByOrderByIdAsc()) {
            resposta.add(SalaResponse.de(sala));
        }
        return resposta;
    }

    public SalaResponse buscarPorId(Long id) {
        return SalaResponse.de(encontrar(id));
    }

    @Transactional
    public SalaResponse alterarCapacidade(Long id, int novaCapacidade) {
        Sala sala = encontrar(id);
        sala.setCapacidade(novaCapacidade);
        return SalaResponse.de(repository.save(sala));
    }

    // Também é usado pelo AulaService para achar a sala de uma aula
    public Sala encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sala " + id + " não encontrada"));
    }
}
