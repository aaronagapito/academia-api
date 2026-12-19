package br.com.aaron.academia.controller;

import br.com.aaron.academia.dto.ProdutoRequest;
import br.com.aaron.academia.dto.ProdutoResponse;
import br.com.aaron.academia.dto.ReposicaoRequest;
import br.com.aaron.academia.model.Setor;
import br.com.aaron.academia.service.ProdutoService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * GET    /produtos                        -> lista os produtos ativos
 * GET    /produtos?setor=LANCHONETE       -> só da lanchonete (ou LOJA)
 * GET    /produtos?abaixoDoMinimo=true    -> só os que precisam de reposição
 * GET    /produtos/{id}                   -> busca um produto
 * POST   /produtos                        -> cadastra
 * PUT    /produtos/{id}                   -> altera nome, setor, preço e estoque mínimo
 * PATCH  /produtos/{id}/reposicao         -> soma unidades ao estoque (e lança o custo, se informado)
 * DELETE /produtos/{id}                   -> desativa
 */
@Tag(name = "Produtos", description = "Produtos da lanchonete e da loja, com controle de estoque")
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @Operation(summary = "Lista os produtos ativos (filtros por setor e estoque baixo)")
    @GetMapping
    public List<ProdutoResponse> listar(@RequestParam(required = false) Setor setor,
                                        @RequestParam(defaultValue = "false") boolean abaixoDoMinimo) {
        return service.listar(setor, abaixoDoMinimo);
    }

    @Operation(summary = "Busca um produto pelo id")
    @GetMapping("/{id}")
    public ProdutoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @Operation(summary = "Cadastra um produto")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProdutoResponse cadastrar(@RequestBody @Valid ProdutoRequest dados) {
        return service.cadastrar(dados);
    }

    @Operation(summary = "Altera nome, setor, preço e estoque mínimo")
    @PutMapping("/{id}")
    public ProdutoResponse atualizar(@PathVariable Long id, @RequestBody @Valid ProdutoRequest dados) {
        return service.atualizar(id, dados);
    }

    @Operation(summary = "Repõe o estoque e, opcionalmente, lança o custo como despesa")
    @PatchMapping("/{id}/reposicao")
    public ProdutoResponse repor(@PathVariable Long id, @RequestBody @Valid ReposicaoRequest dados) {
        return service.reporEstoque(id, dados.quantidade(), dados.custoTotal());
    }

    @Operation(summary = "Desativa um produto")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativar(@PathVariable Long id) {
        service.desativar(id);
    }
}
