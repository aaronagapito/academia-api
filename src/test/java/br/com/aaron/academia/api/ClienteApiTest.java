package br.com.aaron.academia.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ClienteApiTest extends TesteDeApi {

    @Test
    @DisplayName("POST /clientes cadastra e devolve 201 com o cliente ativo")
    void cadastraCliente() throws Exception {
        String cpf = cpfUnico();
        fazerPost("/clientes", """
                {"nome": "Maria Teste", "cpf": "%s", "email": "maria@email.com", "plano": "MENSAL"}
                """.formatted(cpf))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.cpf").value(cpf))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    @DisplayName("Dados inválidos devolvem 400 com o erro de cada campo")
    void validaCampos() throws Exception {
        fazerPost("/clientes", """
                {"nome": "", "cpf": "123", "email": "email-errado", "plano": null}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos"))
                .andExpect(jsonPath("$.detalhes.length()").value(4));
    }

    @Test
    @DisplayName("Não é possível cadastrar dois clientes com o mesmo CPF")
    void naoAceitaCpfRepetido() throws Exception {
        String cpf = cpfUnico();
        String json = """
                {"nome": "Primeiro", "cpf": "%s", "plano": "DIARIA"}
                """.formatted(cpf);
        fazerPost("/clientes", json).andExpect(status().isCreated());

        fazerPost("/clientes", json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Já existe um cliente com o CPF " + cpf));
    }

    @Test
    @DisplayName("Cliente desativado some da listagem")
    void desativaCliente() throws Exception {
        long id = criarCliente("DIARIA");

        fazerDelete("/clientes/" + id).andExpect(status().isNoContent());

        fazerGet("/clientes/" + id).andExpect(jsonPath("$.ativo").value(false));
        fazerGet("/clientes").andExpect(jsonPath("$[*].id", not(hasItem((int) id))));
    }

    @Test
    @DisplayName("Cliente inexistente devolve 404")
    void clienteInexistente() throws Exception {
        fazerGet("/clientes/999999")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Cliente 999999 não encontrado"));
    }
}
