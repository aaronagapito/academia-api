package br.com.aaron.academia.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Transforma os erros da aplicação em respostas JSON organizadas,
 * em vez de mostrar uma página de erro genérica.
 */
@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> tratarNaoEncontrado(RecursoNaoEncontradoException erro) {
        return montarResposta(HttpStatus.NOT_FOUND, erro.getMessage(), null);
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<Map<String, Object>> tratarRegraDeNegocio(RegraDeNegocioException erro) {
        return montarResposta(HttpStatus.BAD_REQUEST, erro.getMessage(), null);
    }

    // Erros de validação (@NotBlank, @Email...) do ClienteRequest
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> tratarValidacao(MethodArgumentNotValidException erro) {
        List<String> detalhes = new ArrayList<>();
        for (FieldError campo : erro.getBindingResult().getFieldErrors()) {
            detalhes.add(campo.getField() + ": " + campo.getDefaultMessage());
        }
        return montarResposta(HttpStatus.BAD_REQUEST, "Dados inválidos", detalhes);
    }

    // JSON mal escrito ou com valor inválido (ex.: plano "ANUAL", data fora do formato)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> tratarJsonInvalido(HttpMessageNotReadableException erro) {
        return montarResposta(HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido. Verifique o formato do JSON, das datas (2026-12-20T07:00:00) e dos valores fixos", null);
    }

    // Parâmetro da URL com tipo errado (ex.: /aulas?data=amanha ou /clientes/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> tratarParametroInvalido(MethodArgumentTypeMismatchException erro) {
        return montarResposta(HttpStatus.BAD_REQUEST, "Valor inválido para o parâmetro '" + erro.getName() + "'", null);
    }

    private ResponseEntity<Map<String, Object>> montarResposta(HttpStatus status, String mensagem, List<String> detalhes) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("dataHora", LocalDateTime.now().toString());
        corpo.put("status", status.value());
        corpo.put("mensagem", mensagem);
        if (detalhes != null) {
            corpo.put("detalhes", detalhes);
        }
        return ResponseEntity.status(status).body(corpo);
    }
}
