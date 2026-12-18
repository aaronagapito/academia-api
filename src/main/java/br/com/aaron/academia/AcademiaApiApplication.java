package br.com.aaron.academia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de partida da aplicação.
 * Ao rodar este main, o Spring Boot liga o servidor web na porta 8080.
 */
@SpringBootApplication
public class AcademiaApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AcademiaApiApplication.class, args);
    }
}
