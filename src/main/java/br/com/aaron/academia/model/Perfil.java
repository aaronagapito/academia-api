package br.com.aaron.academia.model;

/**
 * Perfis de acesso ao sistema.
 * O administrador (proprietário) pode tudo; o funcionário cuida do dia a dia
 * (clientes, aulas, agendamentos, vendas e mensalidades), mas não tem acesso
 * às despesas, ao balanço, aos usuários nem ao cadastro de produtos.
 */
public enum Perfil {
    FUNCIONARIO,
    ADMINISTRADOR
}
