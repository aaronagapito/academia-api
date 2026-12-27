package br.com.aaron.academia.controller;

import br.com.aaron.academia.dto.RelatorioModalidadeResponse;
import br.com.aaron.academia.dto.RelatorioOcupacaoResponse;
import br.com.aaron.academia.dto.RelatorioPlanosResponse;
import br.com.aaron.academia.dto.RelatorioProdutosResponse;
import br.com.aaron.academia.service.RelatorioModalidadeService;
import br.com.aaron.academia.service.RelatorioOcupacaoService;
import br.com.aaron.academia.service.RelatorioPlanosService;
import br.com.aaron.academia.service.RelatorioProdutosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

/**
 * Relatórios gerenciais (exclusivos do administrador).
 * Todos aceitam ?mes=AAAA-MM; sem o parâmetro, usam o mês atual.
 *
 * GET /relatorios/ocupacao                 -> taxa de ocupação das salas
 * GET /relatorios/receita-por-modalidade   -> receita das diárias por sala
 * GET /relatorios/planos                   -> comparação diária x mensalidade
 * GET /relatorios/produtos-mais-vendidos   -> ranking de produtos (?limite=10)
 */
@Tag(name = "Relatórios", description = "Relatórios gerenciais mensais")
@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    private final RelatorioOcupacaoService ocupacaoService;
    private final RelatorioModalidadeService modalidadeService;
    private final RelatorioPlanosService planosService;
    private final RelatorioProdutosService produtosService;

    public RelatorioController(RelatorioOcupacaoService ocupacaoService,
                               RelatorioModalidadeService modalidadeService,
                               RelatorioPlanosService planosService,
                               RelatorioProdutosService produtosService) {
        this.ocupacaoService = ocupacaoService;
        this.modalidadeService = modalidadeService;
        this.planosService = planosService;
        this.produtosService = produtosService;
    }

    @Operation(summary = "Taxa de ocupação das salas no mês")
    @GetMapping("/ocupacao")
    public RelatorioOcupacaoResponse ocupacao(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
        return ocupacaoService.gerar(mesOuAtual(mes));
    }

    @Operation(summary = "Receita dos agendamentos por modalidade no mês")
    @GetMapping("/receita-por-modalidade")
    public RelatorioModalidadeResponse receitaPorModalidade(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
        return modalidadeService.gerar(mesOuAtual(mes));
    }

    @Operation(summary = "Comparação entre os planos diária e mensal no mês")
    @GetMapping("/planos")
    public RelatorioPlanosResponse planos(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
        return planosService.gerar(mesOuAtual(mes));
    }

    @Operation(summary = "Ranking dos produtos mais vendidos no mês")
    @GetMapping("/produtos-mais-vendidos")
    public RelatorioProdutosResponse produtosMaisVendidos(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes,
            @RequestParam(defaultValue = "10") int limite) {
        return produtosService.gerar(mesOuAtual(mes), limite);
    }

    private static YearMonth mesOuAtual(YearMonth mes) {
        if (mes == null) {
            return YearMonth.now();
        }
        return mes;
    }
}
