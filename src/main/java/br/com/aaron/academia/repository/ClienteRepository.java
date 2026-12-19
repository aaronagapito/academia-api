package br.com.aaron.academia.repository;

import br.com.aaron.academia.model.Cliente;
import br.com.aaron.academia.model.TipoPlano;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acesso ao banco de dados dos clientes.
 * Só de herdar JpaRepository, já ganhamos save, findById, findAll, deleteById...
 * Os métodos abaixo o Spring cria sozinho a partir do nome.
 */
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByCpf(String cpf);

    List<Cliente> findByAtivoTrueOrderByNomeAsc();

    List<Cliente> findByAtivoTrueAndPlanoOrderByNomeAsc(TipoPlano plano);
}
