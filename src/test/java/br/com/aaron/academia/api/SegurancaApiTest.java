package br.com.aaron.academia.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.concurrent.atomic.AtomicInteger;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de autenticação e de permissões por perfil.
 */
class SegurancaApiTest extends TesteDeApi {

    private static final AtomicInteger NUMERO = new AtomicInteger();

    @Test
    @DisplayName("Sem usuário e senha, a API responde 401")
    void semLoginResponde401() throws Exception {
        semAutenticacao().perform(get("/clientes"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("Com senha errada, a API responde 401")
    void senhaErradaResponde401() throws Exception {
        semAutenticacao().perform(get("/clientes").with(httpBasic("admin", "senha-errada")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("A documentação Swagger é pública")
    void documentacaoPublica() throws Exception {
        semAutenticacao().perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("A verificação de saúde é pública e indica que a API está no ar")
    void saudePublica() throws Exception {
        semAutenticacao().perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("O funcionário acessa clientes, aulas, agendamentos e vendas")
    void funcionarioAcessaODiaADia() throws Exception {
        MockMvc mvcSemLogin = semAutenticacao();
        for (String url : new String[]{"/clientes", "/aulas", "/agendamentos", "/vendas", "/produtos", "/salas"}) {
            mvcSemLogin.perform(get(url).with(httpBasic("recepcao", "recepcao123"))).andExpect(status().isOk());
        }
    }

    @Test
    @DisplayName("O funcionário não acessa o balanço nem os lançamentos (403)")
    void funcionarioNaoAcessaFinanceiro() throws Exception {
        MockMvc mvcSemLogin = semAutenticacao();
        mvcSemLogin.perform(get("/balanco").with(httpBasic("recepcao", "recepcao123")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensagem").value("Acesso negado: esta operação é restrita ao administrador"));
        mvcSemLogin.perform(get("/lancamentos").with(httpBasic("recepcao", "recepcao123")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("O funcionário não cadastra produtos nem altera a capacidade das salas (403)")
    void funcionarioNaoAlteraCadastrosDoAdministrador() throws Exception {
        MockMvc mvcSemLogin = semAutenticacao();
        mvcSemLogin.perform(post("/produtos").with(httpBasic("recepcao", "recepcao123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "X", "setor": "LOJA", "preco": 10.00, "estoqueMinimo": 1}
                                """))
                .andExpect(status().isForbidden());
        mvcSemLogin.perform(patch("/salas/1/capacidade").with(httpBasic("recepcao", "recepcao123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"capacidade\": 5}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("O funcionário não gerencia usuários (403), mas vê o próprio perfil")
    void funcionarioVeSoOProprioPerfil() throws Exception {
        MockMvc mvcSemLogin = semAutenticacao();
        mvcSemLogin.perform(get("/usuarios").with(httpBasic("recepcao", "recepcao123")))
                .andExpect(status().isForbidden());
        mvcSemLogin.perform(get("/usuarios/me").with(httpBasic("recepcao", "recepcao123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("recepcao"))
                .andExpect(jsonPath("$.perfil").value("FUNCIONARIO"))
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    @DisplayName("O administrador cadastra um funcionário, que já consegue entrar com o perfil certo")
    void administradorCadastraFuncionario() throws Exception {
        String login = "func" + NUMERO.incrementAndGet();

        fazerPost("/usuarios", """
                {"nome": "Novo Funcionário", "login": "%s", "senha": "senha123", "perfil": "FUNCIONARIO"}
                """.formatted(login))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.perfil").value("FUNCIONARIO"));

        MockMvc mvcSemLogin = semAutenticacao();
        mvcSemLogin.perform(get("/clientes").with(httpBasic(login, "senha123"))).andExpect(status().isOk());
        mvcSemLogin.perform(get("/balanco").with(httpBasic(login, "senha123"))).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Não é possível cadastrar dois usuários com o mesmo login")
    void loginUnico() throws Exception {
        fazerPost("/usuarios", """
                {"nome": "Outro", "login": "admin", "senha": "senha123", "perfil": "FUNCIONARIO"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("O login admin já está em uso"));
    }

    @Test
    @DisplayName("Trocar a senha exige a senha atual, e a nova senha passa a valer")
    void trocaDeSenha() throws Exception {
        String login = "func" + NUMERO.incrementAndGet();
        fazerPost("/usuarios", """
                {"nome": "Teste Senha", "login": "%s", "senha": "antiga123", "perfil": "FUNCIONARIO"}
                """.formatted(login)).andExpect(status().isCreated());
        MockMvc mvcSemLogin = semAutenticacao();

        mvcSemLogin.perform(patch("/usuarios/me/senha").with(httpBasic(login, "antiga123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senhaAtual\": \"errada\", \"novaSenha\": \"nova12345\"}"))
                .andExpect(status().isBadRequest());

        mvcSemLogin.perform(patch("/usuarios/me/senha").with(httpBasic(login, "antiga123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senhaAtual\": \"antiga123\", \"novaSenha\": \"nova12345\"}"))
                .andExpect(status().isNoContent());

        mvcSemLogin.perform(get("/usuarios/me").with(httpBasic(login, "antiga123"))).andExpect(status().isUnauthorized());
        mvcSemLogin.perform(get("/usuarios/me").with(httpBasic(login, "nova12345"))).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Usuário desativado não consegue mais entrar")
    void usuarioDesativado() throws Exception {
        String login = "func" + NUMERO.incrementAndGet();
        Integer id = lerCampo(fazerPost("/usuarios", """
                {"nome": "Será Desativado", "login": "%s", "senha": "senha123", "perfil": "FUNCIONARIO"}
                """.formatted(login)), "$.id");

        fazerDelete("/usuarios/" + id).andExpect(status().isNoContent());

        semAutenticacao().perform(get("/clientes").with(httpBasic(login, "senha123")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("O administrador não pode desativar o próprio usuário")
    void adminNaoSeDesativa() throws Exception {
        Integer meuId = lerCampo(fazerGet("/usuarios/me"), "$.id");

        fazerDelete("/usuarios/" + meuId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Você não pode desativar o seu próprio usuário"));
    }
}
