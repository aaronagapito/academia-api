package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.Sala;
import br.com.aaron.academia.model.TipoSala;

/**
 * Dados de uma sala devolvidos pela API.
 */
public record SalaResponse(
        Long id,
        TipoSala tipo,
        String nome,
        int capacidade
) {

    public static SalaResponse de(Sala sala) {
        return new SalaResponse(sala.getId(), sala.getTipo(), sala.getNome(), sala.getCapacidade());
    }
}
