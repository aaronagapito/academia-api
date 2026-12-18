package br.com.aaron.academia.dto;

import br.com.aaron.academia.model.Cliente;
import br.com.aaron.academia.model.TipoPlano;

/**
 * Dados que a API devolve sobre um cliente.
 * Usar uma classe separada evita expor a entidade do banco diretamente.
 */
public record ClienteResponse(
        Long id,
        String nome,
        String cpf,
        String telefone,
        String email,
        TipoPlano plano,
        boolean ativo
) {

    // Converte um Cliente (do banco) em um ClienteResponse (para a resposta)
    public static ClienteResponse de(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getCpf(),
                cliente.getTelefone(),
                cliente.getEmail(),
                cliente.getPlano(),
                cliente.isAtivo()
        );
    }
}
