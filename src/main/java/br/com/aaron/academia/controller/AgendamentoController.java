package br.com.aaron.academia.controller;

import br.com.aaron.academia.dto.AgendamentoRequest;
import br.com.aaron.academia.dto.AgendamentoResponse;
import br.com.aaron.academia.service.AgendamentoService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * GET   /agendamentos                   -> lista todos
 * GET   /agendamentos?clienteId=1       -> agendamentos de um cliente
 * GET   /agendamentos?aulaId=1          -> agendamentos de uma aula
 * GET   /agendamentos/{id}              -> busca um agendamento
 * POST  /agendamentos                   -> cria um agendamento preliminar
 * PATCH /agendamentos/{id}/confirmar    -> confirma e registra o pagamento
 * PATCH /agendamentos/{id}/cancelar     -> cancela (com ou sem reembolso)
 */
@Tag(name = "Agendamentos", description = "Reserva de vagas, confirmação com pagamento e cancelamento com reembolso")
@RestController
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    @Operation(summary = "Lista agendamentos (filtros por cliente e aula)")
    @GetMapping
    public List<AgendamentoResponse> listar(@RequestParam(required = false) Long clienteId,
                                            @RequestParam(required = false) Long aulaId) {
        return service.listar(clienteId, aulaId);
    }

    @Operation(summary = "Busca um agendamento pelo id")
    @GetMapping("/{id}")
    public AgendamentoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @Operation(summary = "Cria um agendamento preliminar")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoResponse agendar(@RequestBody @Valid AgendamentoRequest dados) {
        return service.agendar(dados);
    }

    @Operation(summary = "Confirma o agendamento e registra o pagamento")
    @PatchMapping("/{id}/confirmar")
    public AgendamentoResponse confirmar(@PathVariable Long id) {
        return service.confirmar(id);
    }

    @Operation(summary = "Cancela o agendamento e calcula o reembolso")
    @PatchMapping("/{id}/cancelar")
    public AgendamentoResponse cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }
}
