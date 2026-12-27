package br.com.aaron.academia.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Informações gerais exibidas no topo da documentação Swagger
 * (http://localhost:8080/swagger-ui.html).
 *
 * Também declara a autenticação HTTP Basic: o botão "Authorize" da página
 * pede usuário e senha e os envia em todas as requisições de teste.
 */
@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_DE_LOGIN = "basicAuth";

    @Bean
    public OpenAPI documentacao() {
        return new OpenAPI()
                .components(new Components().addSecuritySchemes(ESQUEMA_DE_LOGIN,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_DE_LOGIN))
                .info(new Info()
                        .title("Academia API")
                        .version("1.0")
                        .description("API REST para gestão de uma academia em Milho Verde - MG: clientes, "
                                + "salas e aulas, agendamentos com reembolso, lanchonete e loja, "
                                + "mensalidades, despesas e balanço mensal. "
                                + "Para testar, clique em Authorize e use admin / admin123 (administrador) "
                                + "ou recepcao / recepcao123 (funcionário).")
                        .contact(new Contact()
                                .name("Aaron Araújo Agapito Guedes")
                                .url("https://github.com/aaronagapito/academia-api")));
    }
}
