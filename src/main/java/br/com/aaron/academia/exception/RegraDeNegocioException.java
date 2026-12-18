package br.com.aaron.academia.exception;

/**
 * Erro lançado quando uma regra da academia é quebrada (ex.: CPF repetido).
 * Vira uma resposta HTTP 400.
 */
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
