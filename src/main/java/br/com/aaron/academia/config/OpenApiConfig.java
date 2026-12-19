package br.com.aaron.academia.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Informações gerais exibidas no topo da documentação Swagger
 * (http://localhost:8080/swagger-ui.html).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacao() {
        return new OpenAPI()
                .info(new Info()
                        .title("Academia API")
                        .version("1.0")
                        .description("API REST para gestão de uma academia em Milho Verde - MG: clientes, "
                                + "salas e aulas, agendamentos com reembolso, lanchonete e loja, "
                                + "mensalidades, despesas e balanço mensal.")
                        .contact(new Contact()
                                .name("Aaron Araújo Agapito Guedes")
                                .url("https://github.com/aaronagapito/academia-api")));
    }
}
