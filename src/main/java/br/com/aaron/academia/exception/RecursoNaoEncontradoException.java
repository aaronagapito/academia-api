package br.com.aaron.academia.exception;

/**
 * Erro lançado quando algo procurado não existe (ex.: cliente com id 99).
 * Vira uma resposta HTTP 404.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
