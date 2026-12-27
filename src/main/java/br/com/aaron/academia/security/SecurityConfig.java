package br.com.aaron.academia.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Regras de segurança da API.
 *
 * - Toda requisição precisa de usuário e senha (HTTP Basic), exceto a documentação
 *   e a verificação de saúde (/actuator/health).
 * - Despesas, balanço, relatórios, usuários, capacidade das salas e cadastro/reposição de
 *   produtos são exclusivos do ADMINISTRADOR (regra do sistema original).
 * - O FUNCIONARIO opera o dia a dia: clientes, aulas, agendamentos, vendas e mensalidades.
 */
@Configuration
public class SecurityConfig {

    private static final String ADMIN = "ADMINISTRADOR";

    @Bean
    public SecurityFilterChain regrasDeAcesso(HttpSecurity http) throws Exception {
        http
                // API sem formulários e sem sessão: cada requisição envia usuário e senha
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Permite que o console do H2 (que usa frames) abra no navegador
                .headers(cabecalhos -> cabecalhos.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(regras -> regras
                        // Documentação, console do banco e verificação de saúde: abertos
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/h2-console/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()

                        // Qualquer usuário logado pode ver o próprio perfil e trocar a própria senha
                        .requestMatchers(HttpMethod.GET, "/usuarios/me").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/usuarios/me/senha").authenticated()

                        // Exclusivo do administrador
                        .requestMatchers("/usuarios/**").hasRole(ADMIN)
                        .requestMatchers("/lancamentos/**").hasRole(ADMIN)
                        .requestMatchers("/balanco/**").hasRole(ADMIN)
                        .requestMatchers("/relatorios/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PATCH, "/salas/*/capacidade").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/produtos").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/produtos/*").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/produtos/*").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PATCH, "/produtos/*/reposicao").hasRole(ADMIN)

                        // Todo o resto: qualquer usuário logado (funcionário ou administrador)
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint(naoAutenticado()))
                .exceptionHandling(erros -> erros
                        .authenticationEntryPoint(naoAutenticado())
                        .accessDeniedHandler(acessoNegado()));

        return http.build();
    }

    // BCrypt: algoritmo de hash próprio para senhas (lento de propósito, dificulta ataques)
    @Bean
    public PasswordEncoder codificadorDeSenha() {
        return new BCryptPasswordEncoder();
    }

    // Resposta 401: faltou login ou a senha está errada
    private AuthenticationEntryPoint naoAutenticado() {
        return (requisicao, resposta, erro) -> {
            // Faz o navegador abrir a janelinha de usuário e senha
            resposta.setHeader("WWW-Authenticate", "Basic realm=\"academia-api\"");
            escreverErro(resposta, 401, "Autenticação necessária: informe usuário e senha válidos");
        };
    }

    // Resposta 403: está logado, mas o perfil não tem permissão
    private AccessDeniedHandler acessoNegado() {
        return (requisicao, resposta, erro) ->
                escreverErro(resposta, 403, "Acesso negado: esta operação é restrita ao administrador");
    }

    // Mesmo formato de erro usado no resto da API (TratadorDeErros)
    private static void escreverErro(HttpServletResponse resposta, int status, String mensagem) throws IOException {
        resposta.setStatus(status);
        resposta.setContentType("application/json;charset=UTF-8");
        resposta.getWriter().write("{\"dataHora\":\"" + LocalDateTime.now()
                + "\",\"status\":" + status
                + ",\"mensagem\":\"" + mensagem + "\"}");
    }
}
