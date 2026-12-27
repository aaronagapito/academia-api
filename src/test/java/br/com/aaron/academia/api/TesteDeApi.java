package br.com.aaron.academia.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base dos testes de integração: sobe a aplicação inteira (com banco H2)
 * e faz requisições HTTP simuladas com o MockMvc, sem abrir porta de rede.
 *
 * Cada teste cria os próprios dados (clientes com CPF único, aulas em dias
 * diferentes), para que os testes não dependam uns dos outros.
 *
 * As requisições passam pelas regras de segurança e, por padrão, são feitas
 * como administrador. Os testes de permissão usam o método semAutenticacao().
 */
@SpringBootTest
abstract class TesteDeApi {

    // Salas criadas pelo data.sql
    static final long SPINNING = 1;
    static final long MUSCULACAO = 2;
    static final long FIT_DANCE = 3;
    static final long PILATES = 4;

    private static final AtomicInteger CONTADOR = new AtomicInteger();

    @Autowired
    private WebApplicationContext contexto;

    MockMvc mvc;

    @BeforeEach
    void configurarMockMvc() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto)
                .apply(springSecurity())
                .defaultRequest(get("/").with(httpBasic("admin", "admin123")))
                .build();
    }

    // MockMvc sem usuário padrão: cada requisição decide se envia login (testes de segurança)
    MockMvc semAutenticacao() {
        return MockMvcBuilders.webAppContextSetup(contexto)
                .apply(springSecurity())
                .build();
    }

    // ---------- requisições ----------

    ResultActions fazerGet(String url) throws Exception {
        return mvc.perform(get(url));
    }

    ResultActions fazerPost(String url, String json) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    ResultActions fazerPut(String url, String json) throws Exception {
        return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put(url)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    ResultActions fazerPatch(String url) throws Exception {
        return mvc.perform(patch(url));
    }

    ResultActions fazerPatch(String url, String json) throws Exception {
        return mvc.perform(patch(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    ResultActions fazerDelete(String url) throws Exception {
        return mvc.perform(delete(url));
    }

    // Lê um campo do JSON da resposta. Ex.: lerCampo(resposta, "$.id")
    static <T> T lerCampo(ResultActions resposta, String caminho) throws Exception {
        return JsonPath.read(resposta.andReturn().getResponse().getContentAsString(), caminho);
    }

    // ---------- dados de teste ----------

    // Gera um CPF de 11 dígitos diferente a cada chamada
    static String cpfUnico() {
        return String.format("9%010d", CONTADOR.incrementAndGet());
    }

    // Um dia futuro diferente a cada chamada, para as aulas não se chocarem
    static LocalDate diaUnico() {
        return LocalDate.now().plusDays(30 + CONTADOR.incrementAndGet());
    }

    long criarCliente(String plano) throws Exception {
        String json = """
                {"nome": "Cliente de Teste", "cpf": "%s", "plano": "%s"}
                """.formatted(cpfUnico(), plano);
        ResultActions resposta = fazerPost("/clientes", json).andExpect(status().isCreated());
        Integer id = lerCampo(resposta, "$.id");
        return id;
    }

    long criarAula(long salaId, LocalDate dia, String hora, int duracaoMinutos) throws Exception {
        String json = """
                {"salaId": %d, "dataHoraInicio": "%sT%s:00", "duracaoMinutos": %d, "instrutor": "Instrutor de Teste"}
                """.formatted(salaId, dia, hora, duracaoMinutos);
        ResultActions resposta = fazerPost("/aulas", json).andExpect(status().isCreated());
        Integer id = lerCampo(resposta, "$.id");
        return id;
    }

    long agendar(long clienteId, long aulaId) throws Exception {
        String json = """
                {"clienteId": %d, "aulaId": %d}
                """.formatted(clienteId, aulaId);
        ResultActions resposta = fazerPost("/agendamentos", json).andExpect(status().isCreated());
        Integer id = lerCampo(resposta, "$.id");
        return id;
    }

    long criarProduto(String setor, String preco, int estoque) throws Exception {
        String json = """
                {"nome": "Produto de Teste", "setor": "%s", "preco": %s, "quantidadeEstoque": %d, "estoqueMinimo": 1}
                """.formatted(setor, preco, estoque);
        ResultActions resposta = fazerPost("/produtos", json).andExpect(status().isCreated());
        Integer id = lerCampo(resposta, "$.id");
        return id;
    }

    int estoqueDo(long produtoId) throws Exception {
        return lerCampo(fazerGet("/produtos/" + produtoId), "$.quantidadeEstoque");
    }
}
