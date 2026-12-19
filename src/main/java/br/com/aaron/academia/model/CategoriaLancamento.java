package br.com.aaron.academia.model;

/**
 * Categorias dos lançamentos financeiros.
 * Cada categoria já sabe se é receita ou despesa, então o tipo
 * nunca precisa ser informado separadamente (e não há como errar).
 */
public enum CategoriaLancamento {

    // Receitas
    MENSALIDADE(TipoLancamento.RECEITA),
    OUTRA_RECEITA(TipoLancamento.RECEITA),

    // Despesas
    ALUGUEL(TipoLancamento.DESPESA),
    ENERGIA(TipoLancamento.DESPESA),
    AGUA(TipoLancamento.DESPESA),
    SALARIOS(TipoLancamento.DESPESA),
    MANUTENCAO(TipoLancamento.DESPESA),
    COMPRA_ESTOQUE(TipoLancamento.DESPESA),
    MARKETING(TipoLancamento.DESPESA),
    OUTRA_DESPESA(TipoLancamento.DESPESA);

    private final TipoLancamento tipo;

    CategoriaLancamento(TipoLancamento tipo) {
        this.tipo = tipo;
    }

    public TipoLancamento getTipo() {
        return tipo;
    }
}
