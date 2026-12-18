package br.com.aaron.academia.service;

import br.com.aaron.academia.dto.ClienteRequest;
import br.com.aaron.academia.dto.ClienteResponse;
import br.com.aaron.academia.exception.RecursoNaoEncontradoException;
import br.com.aaron.academia.exception.RegraDeNegocioException;
import br.com.aaron.academia.model.Cliente;
import br.com.aaron.academia.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Regras de negócio dos clientes.
 * O controller recebe o pedido, o service decide o que fazer
 * e o repository conversa com o banco.
 */
@Service
public class ClienteService {

    private final ClienteRepository repository;

    // O Spring entrega o repository pronto aqui (injeção de dependência)
    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public List<ClienteResponse> listarAtivos() {
        List<ClienteResponse> resposta = new ArrayList<>();
        for (Cliente cliente : repository.findByAtivoTrueOrderByNomeAsc()) {
            resposta.add(ClienteResponse.de(cliente));
        }
        return resposta;
    }

    public ClienteResponse buscarPorId(Long id) {
        return ClienteResponse.de(encontrar(id));
    }

    @Transactional
    public ClienteResponse cadastrar(ClienteRequest dados) {
        // Regra: não pode haver dois clientes com o mesmo CPF
        if (repository.existsByCpf(dados.cpf())) {
            throw new RegraDeNegocioException("Já existe um cliente com o CPF " + dados.cpf());
        }
        Cliente cliente = new Cliente(dados.nome(), dados.cpf(), dados.telefone(), dados.email(), dados.plano());
        Cliente salvo = repository.save(cliente);
        return ClienteResponse.de(salvo);
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest dados) {
        Cliente cliente = encontrar(id);
        // Se mudou o CPF, o novo também não pode estar em uso
        if (!cliente.getCpf().equals(dados.cpf()) && repository.existsByCpf(dados.cpf())) {
            throw new RegraDeNegocioException("Já existe um cliente com o CPF " + dados.cpf());
        }
        cliente.setNome(dados.nome());
        cliente.setCpf(dados.cpf());
        cliente.setTelefone(dados.telefone());
        cliente.setEmail(dados.email());
        cliente.setPlano(dados.plano());
        return ClienteResponse.de(repository.save(cliente));
    }

    /**
     * Desativa o cliente em vez de apagar do banco,
     * para não perder o histórico (agendamentos, pagamentos...).
     */
    @Transactional
    public void desativar(Long id) {
        Cliente cliente = encontrar(id);
        cliente.setAtivo(false);
        repository.save(cliente);
    }

    private Cliente encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente " + id + " não encontrado"));
    }
}
