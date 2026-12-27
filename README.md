# Academia API

[![CI](https://github.com/aaronagapito/academia-api/actions/workflows/ci.yml/badge.svg)](https://github.com/aaronagapito/academia-api/actions/workflows/ci.yml)

API REST para gestão de uma academia de pequeno porte, desenvolvida em Java 17 com Spring Boot. O projeto cobre o cadastro de clientes, as salas de atividades, a grade de aulas, os agendamentos, as vendas da lanchonete e da loja e o controle financeiro, com balanço mensal.

**Status:** em desenvolvimento. As funcionalidades de negócio (Etapas 1 a 5), a infraestrutura (Etapa 6: documentação, testes, integração contínua, segurança, PostgreSQL e Docker) e os relatórios gerenciais (Etapa 7) estão concluídos. As próximas etapas estão descritas na seção [Roteiro de desenvolvimento](#roteiro-de-desenvolvimento).

---

## Sumário

1. [Contexto](#contexto)
2. [Objetivos](#objetivos)
3. [Tecnologias](#tecnologias)
4. [Arquitetura](#arquitetura)
5. [Modelo de dados](#modelo-de-dados)
6. [Regras de negócio](#regras-de-negócio)
7. [Autenticação e perfis de acesso](#autenticação-e-perfis-de-acesso)
8. [Endpoints](#endpoints)
9. [Tratamento de erros](#tratamento-de-erros)
10. [Decisões técnicas](#decisões-técnicas)
11. [Testes automatizados](#testes-automatizados)
12. [Banco de dados e perfis de execução](#banco-de-dados-e-perfis-de-execução)
13. [Executando com Docker](#executando-com-docker)
14. [Como executar](#como-executar)
15. [Roteiro de desenvolvimento](#roteiro-de-desenvolvimento)
16. [Autor](#autor)

---

## Contexto

O sistema foi concebido para uma academia localizada em Milho Verde, distrito de Diamantina (MG). Por estar em uma região turística, o estabelecimento atende tanto moradores quanto visitantes de curta permanência e, por isso, trabalha com duas formas de cobrança: **mensalidade** e **diária**.

A academia possui quatro salas de atividades (spinning, musculação, fit dance e pilates), uma lanchonete e uma pequena loja de artigos esportivos. O controle de clientes, horários, vendas e caixa feito de forma manual tende a gerar retrabalho, informações desencontradas e dificuldade para acompanhar o resultado financeiro do negócio.

Este projeto é a evolução de um sistema desenvolvido na disciplina de Programação Orientada a Objetos do curso de Sistemas de Informação da UFVJM. A versão acadêmica funcionava em linha de comando e persistia os dados em arquivos JSON. Nesta versão, o mesmo domínio é reconstruído como uma API REST, com banco de dados relacional e uma arquitetura em camadas adequada a uma aplicação real.

## Objetivos

- Centralizar as informações da academia em uma única aplicação, acessível por qualquer interface (web, mobile ou painel administrativo).
- Garantir que as regras de negócio do estabelecimento sejam aplicadas de forma consistente pelo sistema, e não dependam de controle manual.
- Manter um código organizado, documentado e de fácil manutenção, seguindo práticas usuais do mercado para aplicações Spring Boot.

## Tecnologias

| Categoria | Tecnologia |
|---|---|
| Linguagem | Java 17 |
| Framework | Spring Boot (Spring Web MVC, Spring Data JPA, Bean Validation) |
| Segurança | Spring Security (HTTP Basic, BCrypt, controle de acesso por perfil) |
| Persistência | JPA / Hibernate |
| Banco de dados | PostgreSQL (produção) e H2 em memória (desenvolvimento e testes) |
| Migrations | Flyway |
| Documentação | springdoc-openapi (OpenAPI 3 e Swagger UI) |
| Testes | JUnit 5, AssertJ, MockMvc |
| Integração contínua | GitHub Actions |
| Contêineres | Docker e Docker Compose |
| Monitoramento | Spring Boot Actuator (verificação de saúde) |
| Build e dependências | Maven, com Maven Wrapper incluído no repositório |
| Versionamento | Git e GitHub |

## Arquitetura

A aplicação segue uma arquitetura em camadas, na qual cada pacote possui uma responsabilidade bem definida:

```
src/main/java/br/com/aaron/academia
├── controller    Recebe as requisições HTTP e devolve as respostas
├── service       Concentra as regras de negócio
├── repository    Realiza o acesso ao banco de dados
├── model         Entidades mapeadas para tabelas
├── dto           Objetos de entrada e saída da API
├── exception     Exceções da aplicação e tratamento centralizado de erros
└── config        Carga de dados de demonstração na inicialização
```

O fluxo de uma requisição é o seguinte:

```
Cliente HTTP → Controller → Service → Repository → Banco de dados
```

O controller valida o formato dos dados recebidos e delega o processamento ao service. O service aplica as regras de negócio e utiliza o repository para consultar ou gravar informações. Essa separação permite alterar uma camada, como o banco de dados, sem impactar as demais, além de facilitar a criação de testes.

## Modelo de dados

### Cliente

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | Long | Identificador gerado automaticamente pelo banco |
| `nome` | String | Nome do cliente (obrigatório) |
| `cpf` | String | CPF com 11 dígitos, sem pontuação (obrigatório e único) |
| `telefone` | String | Telefone de contato |
| `email` | String | E-mail de contato (formato validado) |
| `plano` | Enum | Forma de cobrança: `DIARIA` ou `MENSAL` (obrigatório) |
| `ativo` | Boolean | Indica se o cliente está ativo no sistema |

### Sala

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | Long | Identificador da sala |
| `tipo` | Enum | Modalidade: `SPINNING`, `MUSCULACAO`, `FIT_DANCE` ou `PILATES` (único) |
| `nome` | String | Nome de exibição |
| `capacidade` | Integer | Número máximo de alunos por aula |

### Aula

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | Long | Identificador gerado automaticamente pelo banco |
| `sala` | Sala | Sala em que a aula acontece (relacionamento muitos-para-um) |
| `dataHoraInicio` | LocalDateTime | Data e horário de início |
| `duracaoMinutos` | Integer | Duração, entre 30 e 180 minutos |
| `instrutor` | String | Nome do instrutor responsável |
| `ativa` | Boolean | Indica se a aula está mantida ou foi cancelada |

### Agendamento

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | Long | Identificador gerado automaticamente pelo banco |
| `cliente` | Cliente | Cliente que fez a reserva (muitos-para-um) |
| `aula` | Aula | Aula reservada (muitos-para-um) |
| `status` | Enum | `PRELIMINAR`, `CONFIRMADO`, `CANCELADO_COM_REEMBOLSO` ou `CANCELADO_SEM_REEMBOLSO` |
| `dataHoraCriacao` | LocalDateTime | Momento da reserva |
| `dataHoraConfirmacao` | LocalDateTime | Momento da confirmação e do pagamento |
| `dataHoraCancelamento` | LocalDateTime | Momento do cancelamento |
| `valorPago` | BigDecimal | Valor registrado na confirmação |
| `valorReembolso` | BigDecimal | Valor devolvido no cancelamento |

### Produto

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | Long | Identificador gerado automaticamente pelo banco |
| `nome` | String | Nome do produto |
| `setor` | Enum | `LANCHONETE` ou `LOJA` |
| `preco` | BigDecimal | Preço de venda atual |
| `quantidadeEstoque` | Integer | Unidades disponíveis |
| `estoqueMinimo` | Integer | Quantidade abaixo da qual o produto precisa de reposição |
| `ativo` | Boolean | Indica se o produto continua à venda |

### Venda e ItemVenda

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | Long | Identificador da venda |
| `cliente` | Cliente | Comprador (opcional, pois muitos compradores são turistas sem cadastro) |
| `dataHora` | LocalDateTime | Momento da venda |
| `formaPagamento` | Enum | `DINHEIRO`, `PIX`, `CARTAO_DEBITO` ou `CARTAO_CREDITO` |
| `status` | Enum | `CONCLUIDA` ou `CANCELADA` |
| `itens` | List&lt;ItemVenda&gt; | Produtos vendidos, cada um com quantidade e preço unitário |
| `valorTotal` | BigDecimal | Calculado a partir dos itens (não armazenado) |

### Lançamento

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | Long | Identificador gerado automaticamente pelo banco |
| `categoria` | Enum | Receitas: `MENSALIDADE`, `OUTRA_RECEITA`. Despesas: `ALUGUEL`, `ENERGIA`, `AGUA`, `SALARIOS`, `MANUTENCAO`, `COMPRA_ESTOQUE`, `MARKETING`, `OUTRA_DESPESA` |
| `tipo` | Enum | `RECEITA` ou `DESPESA`, derivado da categoria (não armazenado) |
| `descricao` | String | Descrição do lançamento |
| `valor` | BigDecimal | Valor |
| `data` | LocalDate | Data de competência |
| `cliente` | Cliente | Cliente que pagou (apenas mensalidades) |
| `mesReferencia` | String | Mês pago, no formato `AAAA-MM` (apenas mensalidades) |

Relacionamentos:

```
Sala 1 ──── N Aula 1 ──── N Agendamento N ──── 1 Cliente
                                                   │ 1
                                                   │
                                                   N (opcional)
Produto 1 ──── N ItemVenda N ──────────── 1 Venda
```

### Ciclo de vida de um agendamento

```
                 confirmar (registra pagamento)
  PRELIMINAR ─────────────────────────────────────▶ CONFIRMADO
      │                                                 │
      │ cancelar                                        │ cancelar
      ▼                                                 ▼
  CANCELADO_SEM_REEMBOLSO ◀── menos de 3 dias ──┬── 3 dias ou mais ──▶ CANCELADO_COM_REEMBOLSO (50%)
                                                │
                       aula cancelada pela academia ──▶ CANCELADO_COM_REEMBOLSO (100%)
```

## Regras de negócio

| Código | Regra |
|---|---|
| RN01 | Não é permitido cadastrar dois clientes com o mesmo CPF, inclusive na alteração de um cadastro existente. |
| RN02 | Nome, CPF e plano são obrigatórios. O CPF deve conter exatamente 11 dígitos numéricos e o e-mail, quando informado, deve ter formato válido. |
| RN03 | A exclusão de um cliente é lógica: o registro é marcado como inativo e preservado no banco, para não comprometer o histórico de agendamentos e pagamentos. |
| RN04 | A listagem retorna apenas clientes ativos, em ordem alfabética. |
| RN05 | A academia possui quatro salas fixas, criadas na inicialização. Não é possível cadastrar ou remover salas pela API, apenas ajustar a capacidade (entre 1 e 100 pessoas). |
| RN06 | Uma aula só pode ser marcada para uma data futura e deve durar entre 30 e 180 minutos. |
| RN07 | Uma sala não pode ter duas aulas com horários sobrepostos. A verificação considera o intervalo completo de cada aula (início e término), e não apenas o horário de início. |
| RN08 | Aulas que já começaram não podem ser alteradas nem canceladas. |
| RN09 | O cancelamento de uma aula é lógico: o registro é mantido e deixa de aparecer na grade. |
| RN10 | As vagas disponíveis de uma aula correspondem à capacidade da sala menos os agendamentos ativos (preliminares e confirmados). |
| RN11 | Apenas clientes ativos podem agendar, e apenas em aulas ativas que ainda não começaram. |
| RN12 | O agendamento é criado como preliminar e já reserva a vaga. Não é possível agendar uma aula sem vagas. |
| RN13 | Um cliente não pode ter dois agendamentos ativos na mesma aula, nem em aulas com horários sobrepostos. |
| RN14 | A confirmação registra o pagamento: clientes do plano diária pagam o valor da diária (configurável, padrão R$ 30,00); clientes do plano mensal têm a aula coberta pela mensalidade. Só é possível confirmar antes do início da aula. |
| RN15 | No cancelamento pelo cliente, um agendamento confirmado com pelo menos 3 dias de antecedência recebe reembolso de 50% do valor pago. Com menos de 3 dias, ou se ainda estiver preliminar, não há reembolso. |
| RN16 | Quando a academia cancela uma aula, todos os agendamentos ativos dela são cancelados, e os confirmados recebem reembolso integral. |
| RN17 | A capacidade de uma sala não pode ser reduzida abaixo do número de alunos já agendados em suas aulas futuras, e uma aula não pode ser movida para uma sala que não comporte os alunos já agendados. |
| RN18 | O status `CANCELADO_COM_REEMBOLSO` é usado apenas quando há valor a devolver. Agendamentos de clientes do plano mensal, cobertos pela mensalidade, são cancelados como `CANCELADO_SEM_REEMBOLSO`. |
| RN19 | Apenas produtos ativos podem ser vendidos. Produtos não são excluídos, e sim desativados, para preservar o histórico de vendas. |
| RN20 | Uma venda só é registrada se houver estoque suficiente para todos os itens. Se qualquer item falhar, a venda inteira é recusada e nenhum estoque é alterado. |
| RN21 | Itens repetidos do mesmo produto em uma venda são somados antes da verificação de estoque. |
| RN22 | O estoque é baixado automaticamente na venda e devolvido automaticamente no cancelamento. Uma venda cancelada não pode ser cancelada novamente. |
| RN23 | O preço unitário é registrado no item no momento da venda. Alterações posteriores no preço do produto não modificam vendas já realizadas. |
| RN24 | A quantidade em estoque não pode ser editada diretamente: ela só muda por vendas, cancelamentos e reposições, de forma que todo movimento tenha uma origem. |
| RN25 | Produtos com estoque abaixo do mínimo são sinalizados (`abaixoDoMinimo`) e podem ser listados como alerta de reposição. |
| RN26 | O cliente é opcional na venda; quando informado, deve estar ativo. |
| RN27 | O tipo de um lançamento (receita ou despesa) é determinado pela categoria, o que impede, por exemplo, registrar um aluguel como receita. |
| RN28 | A mensalidade só pode ser paga por clientes ativos do plano mensal, uma única vez para cada mês de referência. O valor é configurável (padrão R$ 120,00). |
| RN29 | Mensalidades são registradas apenas pelo endpoint próprio, que exige o cliente e o mês de referência. |
| RN30 | Meses anteriores são considerados fechados: só é possível registrar ou excluir lançamentos com data no mês atual, e não são aceitas datas futuras. Assim, um balanço já apresentado não é alterado depois. |
| RN31 | Ao repor o estoque, o custo da compra pode ser informado; nesse caso, ele é lançado automaticamente como despesa de `COMPRA_ESTOQUE`. |
| RN32 | No balanço, o pagamento de um agendamento é contabilizado no mês da confirmação, e o reembolso é descontado no mês do cancelamento. Vendas canceladas não geram receita. |
| RN33 | Receitas de agendamentos e vendas não são duplicadas em lançamentos: o balanço as calcula diretamente a partir dos próprios registros. |
| RN34 | Despesas, balanço, gestão de usuários, capacidade das salas e cadastro e reposição de produtos são restritos ao perfil administrador. |
| RN35 | O login de cada usuário é único. Usuários não são excluídos, e sim desativados; um usuário desativado não consegue se autenticar. |
| RN36 | A troca de senha exige a senha atual. O administrador não pode desativar o próprio usuário. |
| RN37 | A taxa de ocupação de uma sala é a razão entre as vagas ocupadas (agendamentos preliminares ou confirmados) e as vagas ofertadas (capacidade da sala multiplicada pelo número de aulas ativas do mês). Agendamentos cancelados não ocupam vaga. |
| RN38 | Os relatórios financeiros seguem os mesmos critérios do balanço (RN32): a soma da receita líquida por modalidade é igual à receita de agendamentos menos os reembolsos do balanço do mesmo mês. |
| RN39 | Na comparação entre planos, a receita da diária corresponde aos agendamentos confirmados com valor pago, descontados os reembolsos; a receita do plano mensal corresponde às mensalidades registradas no mês. |
| RN40 | O ranking de produtos considera apenas vendas concluídas, usa o preço registrado no momento da venda e ordena por quantidade vendida, receita e nome. O limite do ranking vai de 1 a 50 itens. |
| RN41 | Os relatórios gerenciais são restritos ao perfil administrador. |

## Autenticação e perfis de acesso

Todas as requisições exigem usuário e senha, enviados pelo esquema HTTP Basic. A única exceção é a documentação (Swagger). As senhas são armazenadas apenas como hash BCrypt.

O sistema possui dois perfis, conforme a especificação original da academia:

| Funcionalidade | Funcionário | Administrador |
|---|:---:|:---:|
| Clientes, aulas, agendamentos e vendas | Sim | Sim |
| Consulta de salas e produtos | Sim | Sim |
| Registro de mensalidades e consulta de pendências | Sim | Sim |
| Ver o próprio perfil e trocar a própria senha | Sim | Sim |
| Cadastro, alteração e reposição de produtos | Não | Sim |
| Alteração da capacidade das salas | Não | Sim |
| Despesas, lançamentos e balanço mensal | Não | Sim |
| Relatórios gerenciais | Não | Sim |
| Gestão de usuários | Não | Sim |

Requisições sem credenciais ou com senha incorreta recebem `401 Unauthorized`; requisições de um perfil sem permissão recebem `403 Forbidden`. Ambas seguem o mesmo formato JSON de erro do restante da API.

**Usuários de demonstração**, criados automaticamente ao iniciar a aplicação:

| Perfil | Usuário | Senha |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Funcionário | `recepcao` | `recepcao123` |

Essas credenciais existem apenas para avaliação do projeto e devem ser substituídas em qualquer ambiente real.

| Método | Endpoint | Descrição | Respostas |
|---|---|---|---|
| `GET` | `/usuarios/me` | Retorna o usuário autenticado | `200`, `401` |
| `PATCH` | `/usuarios/me/senha` | Troca a própria senha (exige a senha atual) | `204`, `400`, `401` |
| `GET` | `/usuarios` | Lista os usuários (administrador) | `200`, `403` |
| `POST` | `/usuarios` | Cadastra um usuário (administrador) | `201`, `400`, `403` |
| `DELETE` | `/usuarios/{id}` | Desativa um usuário (administrador) | `204`, `400`, `403`, `404` |

## Endpoints

URL base: `http://localhost:8080`

A documentação interativa, gerada automaticamente a partir do código, fica disponível em **http://localhost:8080/swagger-ui.html** com a aplicação em execução. Nela é possível consultar todos os endpoints, os formatos de entrada e saída e executar requisições diretamente pelo navegador, após informar um dos usuários de demonstração no botão **Authorize**. A especificação OpenAPI em JSON está em `http://localhost:8080/v3/api-docs`.

| Método | Rota | Descrição | Respostas |
|---|---|---|---|
| `GET` | `/clientes` | Lista os clientes ativos | `200` |
| `GET` | `/clientes/{id}` | Retorna um cliente pelo identificador | `200`, `404` |
| `POST` | `/clientes` | Cadastra um novo cliente | `201`, `400` |
| `PUT` | `/clientes/{id}` | Atualiza os dados de um cliente | `200`, `400`, `404` |
| `DELETE` | `/clientes/{id}` | Desativa um cliente | `204`, `404` |
| `GET` | `/salas` | Lista as quatro salas | `200` |
| `GET` | `/salas/{id}` | Retorna uma sala | `200`, `404` |
| `PATCH` | `/salas/{id}/capacidade` | Altera a capacidade de uma sala | `200`, `400`, `404` |
| `GET` | `/aulas` | Lista a grade de aulas dos próximos sete dias | `200` |
| `GET` | `/aulas?data=AAAA-MM-DD` | Lista as aulas de um dia | `200`, `400` |
| `GET` | `/aulas?salaId={id}` | Lista as aulas de uma sala (pode ser combinado com `data`) | `200`, `404` |
| `GET` | `/aulas/{id}` | Retorna uma aula | `200`, `404` |
| `POST` | `/aulas` | Marca uma nova aula | `201`, `400`, `404` |
| `PUT` | `/aulas/{id}` | Altera uma aula | `200`, `400`, `404` |
| `DELETE` | `/aulas/{id}` | Cancela uma aula e os agendamentos dela | `204`, `400`, `404` |
| `GET` | `/agendamentos` | Lista os agendamentos (filtros opcionais `clienteId` e `aulaId`) | `200` |
| `GET` | `/agendamentos/{id}` | Retorna um agendamento | `200`, `404` |
| `POST` | `/agendamentos` | Cria um agendamento preliminar | `201`, `400`, `404` |
| `PATCH` | `/agendamentos/{id}/confirmar` | Confirma o agendamento e registra o pagamento | `200`, `400`, `404` |
| `PATCH` | `/agendamentos/{id}/cancelar` | Cancela o agendamento e calcula o reembolso | `200`, `400`, `404` |
| `GET` | `/produtos` | Lista os produtos ativos (filtros opcionais `setor` e `abaixoDoMinimo=true`) | `200` |
| `GET` | `/produtos/{id}` | Retorna um produto | `200`, `404` |
| `POST` | `/produtos` | Cadastra um produto | `201`, `400` |
| `PUT` | `/produtos/{id}` | Altera nome, setor, preço e estoque mínimo | `200`, `400`, `404` |
| `PATCH` | `/produtos/{id}/reposicao` | Adiciona unidades ao estoque e, opcionalmente, lança o custo da compra como despesa | `200`, `400`, `404` |
| `DELETE` | `/produtos/{id}` | Desativa um produto | `204`, `404` |
| `GET` | `/vendas` | Lista as vendas (filtro opcional `data`) | `200` |
| `GET` | `/vendas/{id}` | Retorna uma venda com seus itens | `200`, `404` |
| `POST` | `/vendas` | Registra uma venda e baixa o estoque | `201`, `400`, `404` |
| `PATCH` | `/vendas/{id}/cancelar` | Cancela a venda e devolve os produtos ao estoque | `200`, `400`, `404` |
| `GET` | `/lancamentos` | Lista os lançamentos de um mês (filtros opcionais `mes=AAAA-MM` e `tipo`) | `200`, `400` |
| `POST` | `/lancamentos` | Registra uma despesa ou outra receita | `201`, `400` |
| `DELETE` | `/lancamentos/{id}` | Exclui um lançamento do mês atual | `204`, `400`, `404` |
| `POST` | `/mensalidades` | Registra o pagamento de uma mensalidade | `201`, `400`, `404` |
| `GET` | `/mensalidades/pendentes` | Lista os clientes mensais que não pagaram o mês (filtro opcional `mes`) | `200`, `400` |
| `GET` | `/balanco` | Gera o balanço financeiro de um mês (filtro opcional `mes`; padrão: mês atual) | `200`, `400` |
| `GET` | `/relatorios/ocupacao` | Taxa de ocupação de cada sala no mês (filtro opcional `mes`) | `200`, `400` |
| `GET` | `/relatorios/receita-por-modalidade` | Receita bruta, reembolsos e receita líquida dos agendamentos por sala (filtro opcional `mes`) | `200`, `400` |
| `GET` | `/relatorios/planos` | Comparação entre os planos diária e mensal: clientes ativos, pagamentos, receita, média por cliente e participação (filtro opcional `mes`) | `200`, `400` |
| `GET` | `/relatorios/produtos-mais-vendidos` | Ranking dos produtos mais vendidos (filtros opcionais `mes` e `limite`, padrão 10) | `200`, `400` |

### Exemplo: cadastro de cliente

Requisição:

```http
POST /clientes
Content-Type: application/json

{
  "nome": "Diego Alves",
  "cpf": "44455566677",
  "telefone": "38999990004",
  "email": "diego@email.com",
  "plano": "DIARIA"
}
```

Resposta (`201 Created`):

```json
{
  "id": 4,
  "nome": "Diego Alves",
  "cpf": "44455566677",
  "telefone": "38999990004",
  "email": "diego@email.com",
  "plano": "DIARIA",
  "ativo": true
}
```

### Exemplo: tentativa de marcar aula em horário ocupado

Requisição:

```http
POST /aulas
Content-Type: application/json

{
  "salaId": 3,
  "dataHoraInicio": "2026-12-20T10:30:00",
  "duracaoMinutos": 60,
  "instrutor": "Outro Instrutor"
}
```

Resposta (`400 Bad Request`), considerando que já existe uma aula das 10h00 às 11h00 na mesma sala:

```json
{
  "dataHora": "2026-12-18T09:15:02.417",
  "status": 400,
  "mensagem": "A sala Fit Dance já tem uma aula de 20/12/2026 10:00 até 20/12/2026 11:00"
}
```

### Exemplo: cancelamento com reembolso

Cliente do plano diária, com agendamento confirmado (R$ 30,00 pagos), cancelando cinco dias antes da aula:

```http
PATCH /agendamentos/3/cancelar
```

Resposta (`200 OK`):

```json
{
  "id": 3,
  "clienteId": 2,
  "clienteNome": "Bruno Lima",
  "aulaId": 5,
  "sala": "Musculação",
  "dataHoraAula": "2026-12-23T18:00:00",
  "status": "CANCELADO_COM_REEMBOLSO",
  "dataHoraCriacao": "2026-12-18T23:58:10.114",
  "dataHoraConfirmacao": "2026-12-18T23:58:10.131",
  "dataHoraCancelamento": "2026-12-18T23:58:10.152",
  "valorPago": 30.00,
  "valorReembolso": 15.00
}
```

### Exemplo: venda na lanchonete e na loja

Requisição:

```http
POST /vendas
Content-Type: application/json

{
  "clienteId": 2,
  "formaPagamento": "CARTAO_DEBITO",
  "itens": [
    { "produtoId": 3, "quantidade": 1 },
    { "produtoId": 5, "quantidade": 1 }
  ]
}
```

Resposta (`201 Created`):

```json
{
  "id": 2,
  "clienteId": 2,
  "clienteNome": "Bruno Lima",
  "dataHora": "2026-12-19T18:40:12.551",
  "formaPagamento": "CARTAO_DEBITO",
  "status": "CONCLUIDA",
  "dataHoraCancelamento": null,
  "valorTotal": 39.00,
  "itens": [
    { "produtoId": 3, "produtoNome": "Açaí 300 ml", "quantidade": 1, "precoUnitario": 14.00, "subtotal": 14.00 },
    { "produtoId": 5, "produtoNome": "Garrafa squeeze", "quantidade": 1, "precoUnitario": 25.00, "subtotal": 25.00 }
  ]
}
```

### Exemplo: balanço mensal

```http
GET /balanco?mes=2026-12
```

Resposta (`200 OK`):

```json
{
  "mes": "2026-12",
  "receitas": {
    "mensalidades": 240.00,
    "agendamentosDiaria": 60.00,
    "reembolsosAgendamentos": 15.00,
    "vendasLanchonete": 29.50,
    "vendasLoja": 25.00,
    "outrasReceitas": 200.00,
    "total": 539.50
  },
  "despesas": {
    "porCategoria": {
      "ALUGUEL": 1200.00,
      "ENERGIA": 280.00,
      "AGUA": 90.00,
      "MANUTENCAO": 150.00,
      "COMPRA_ESTOQUE": 90.00
    },
    "total": 1810.00
  },
  "resultado": -1270.50,
  "situacao": "PREJUIZO"
}
```

O total de receitas soma todas as origens e subtrai os reembolsos. O resultado é a diferença entre receitas e despesas, e a situação indica `LUCRO`, `PREJUIZO` ou `EQUILIBRIO`.

### Exemplo: ocupação das salas

```http
GET /relatorios/ocupacao?mes=2026-12
```

Resposta (`200 OK`):

```json
{
  "mes": "2026-12",
  "salas": [
    { "salaId": 1, "sala": "Spinning",   "capacidade": 15, "aulas": 8,  "vagasOfertadas": 120, "vagasOcupadas": 87,  "taxaOcupacao": 72.5 },
    { "salaId": 2, "sala": "Musculação", "capacidade": 30, "aulas": 10, "vagasOfertadas": 300, "vagasOcupadas": 186, "taxaOcupacao": 62.0 },
    { "salaId": 3, "sala": "Fit Dance",  "capacidade": 20, "aulas": 6,  "vagasOfertadas": 120, "vagasOcupadas": 102, "taxaOcupacao": 85.0 },
    { "salaId": 4, "sala": "Pilates",    "capacidade": 10, "aulas": 4,  "vagasOfertadas": 40,  "vagasOcupadas": 38,  "taxaOcupacao": 95.0 }
  ],
  "totalAulas": 28,
  "totalVagasOfertadas": 580,
  "totalVagasOcupadas": 413,
  "taxaOcupacaoGeral": 71.2
}
```

No exemplo, o Pilates opera quase lotado (95%), o que indica demanda para novas turmas, enquanto a Musculação tem a menor ocupação. Os percentuais têm uma casa decimal; uma sala sem aulas no mês aparece com taxa `0.0`.

O arquivo [`api.http`](api.http) reúne exemplos de todas as requisições, incluindo os casos de erro, e pode ser executado diretamente no VS Code com a extensão REST Client.

## Tratamento de erros

Os erros são tratados de forma centralizada por uma classe anotada com `@RestControllerAdvice`. Todas as respostas de erro seguem o mesmo formato, o que facilita o consumo da API por aplicações cliente.

Exemplo de resposta para dados inválidos (`400 Bad Request`):

```json
{
  "dataHora": "2026-12-17T22:33:48.802",
  "status": 400,
  "mensagem": "Dados inválidos",
  "detalhes": [
    "cpf: O CPF deve ter 11 números, sem pontos ou traço",
    "nome: O nome é obrigatório",
    "email: E-mail inválido",
    "plano: O plano é obrigatório (DIARIA ou MENSAL)"
  ]
}
```

Exemplo de resposta para recurso inexistente (`404 Not Found`):

```json
{
  "dataHora": "2026-12-17T22:33:48.828",
  "status": 404,
  "mensagem": "Cliente 999 não encontrado"
}
```

## Decisões técnicas

**Uso de DTOs.** A API recebe dados por meio de `ClienteRequest` e responde com `ClienteResponse`, em vez de expor diretamente a entidade `Cliente`. Isso desacopla o contrato da API da estrutura do banco de dados e evita que campos internos sejam alterados indevidamente por uma requisição.

**Validação na entrada.** As restrições de formato são declaradas com Bean Validation (`@NotBlank`, `@Pattern`, `@Email`, `@NotNull`) no DTO de entrada. Dessa forma, dados inválidos são rejeitados antes de chegar à camada de negócio.

**Regras de negócio no service.** Verificações que dependem do estado do sistema, como a unicidade do CPF, ficam na camada de serviço, separadas da camada web.

**Exclusão lógica.** Remover fisicamente um cliente apagaria a referência de registros futuros, como agendamentos e pagamentos. Por isso, a operação de exclusão apenas desativa o cadastro.

**Injeção de dependências por construtor.** As dependências são recebidas pelo construtor, o que deixa explícito o que cada classe utiliza e facilita a substituição por objetos simulados em testes.

**Verificação de conflito de horário.** Para identificar sobreposição, o sistema busca apenas as aulas da mesma sala que começam até 180 minutos (duração máxima permitida) antes do novo horário, e então compara os intervalos. Dois intervalos se sobrepõem quando um começa antes de o outro terminar. Assim, a consulta ao banco é limitada, e a regra fica concentrada em um método da própria entidade (`Aula.temConflitoCom`).

**Regras de estado na entidade.** As transições de um agendamento (confirmar, cancelar pelo cliente e cancelar pela academia) são métodos da própria classe `Agendamento`. A entidade impede mudanças inválidas, como confirmar um agendamento já cancelado, independentemente de quem a utilize. O service apenas carrega os dados, chama o método adequado e converte eventuais violações em respostas `400`.

**Vagas calculadas, não armazenadas.** O número de vagas disponíveis é obtido a partir da contagem de agendamentos ativos, em vez de ser mantido em um campo que precise ser incrementado e decrementado. Isso elimina o risco de o contador ficar inconsistente com os agendamentos reais.

**Valores monetários com `BigDecimal`.** Valores pagos e reembolsos usam `BigDecimal` com duas casas decimais, evitando os erros de arredondamento dos tipos `double` e `float`. O valor da diária é configurado no `application.properties`, sem necessidade de alterar o código.

**Venda atômica com `@Transactional`.** O registro de uma venda altera o estoque de vários produtos. Todo o processo ocorre em uma única transação: se um item não tiver estoque, a exceção desfaz as baixas já feitas nos itens anteriores, e o banco permanece como estava.

**Preço congelado no item.** O `ItemVenda` armazena o preço praticado no momento da venda, em vez de consultar o preço atual do produto. Isso garante que relatórios de vendas antigas continuem corretos mesmo após reajustes.

**Estoque protegido pela entidade.** A quantidade em estoque só pode ser alterada pelos métodos `baixarEstoque` e `reporEstoque` da classe `Produto`, que impedem saldo negativo. Não há setter para esse campo, e a API de alteração de produto não o modifica.

**Balanço calculado a partir dos fatos.** O balanço não depende de um registro paralelo de receitas: ele lê os agendamentos confirmados, os reembolsos, as vendas concluídas e os lançamentos do mês. Cada valor tem uma única origem, o que evita divergências entre o caixa e as operações.

**Categoria determina o tipo.** O `enum CategoriaLancamento` associa cada categoria a `RECEITA` ou `DESPESA`. O tipo não é informado pelo usuário, e por isso não pode ser registrado de forma inconsistente.

**Fechamento de mês.** A restrição de alterar apenas lançamentos do mês corrente simula o fechamento contábil, comum em sistemas financeiros: números já reportados não mudam retroativamente.

**Documentação gerada a partir do código.** A especificação OpenAPI é produzida pelo springdoc com base nos controllers, nos DTOs e nas anotações de validação. Cada controller recebe um `@Tag` e cada endpoint um `@Operation`, de modo que a documentação permanece sincronizada com a implementação, sem um arquivo separado para manter.

**Testes em duas camadas.** As regras de negócio que vivem nas entidades são testadas isoladamente, o que torna esses testes rápidos e precisos. Os testes de integração percorrem o caminho completo de uma requisição (controller, service, repository e banco) e confirmam o comportamento observado por quem consome a API.

**Autorização centralizada.** As permissões por perfil ficam em um único lugar (`SecurityConfig`), declaradas por rota e método HTTP. Os controllers e services não precisam verificar o perfil do usuário, e uma leitura do arquivo basta para conhecer todas as regras de acesso.

**HTTP Basic e API sem sessão.** A API não mantém sessão no servidor: cada requisição envia as credenciais. É um esquema simples, suportado nativamente pelo Swagger e por clientes HTTP, e adequado ao escopo atual. A evolução natural para um front-end próprio seria a emissão de tokens (JWT).

**Senhas com BCrypt.** As senhas são armazenadas como hash BCrypt, um algoritmo projetado para ser lento e dificultar ataques de força bruta. Nem o hash é exposto pela API.

**Imagem Docker em duas etapas.** O JDK e o Maven são necessários apenas para compilar. A imagem final contém somente o JRE e o `.jar`, o que reduz o tamanho e a superfície de ataque. As dependências são baixadas em uma camada separada do código, de modo que alterações no código não obrigam a baixar tudo novamente. A aplicação roda com um usuário comum, e não como `root`.

**Verificação de saúde pública.** O Actuator expõe apenas `/actuator/health`, sem detalhes internos. O endpoint é usado pelo teste de fumaça do CI e permite que orquestradores e servidores saibam se a API está no ar sem precisar de credenciais.

**Relatórios coerentes com o balanço.** Os relatórios financeiros reutilizam os critérios de contabilização do balanço (mês da confirmação para pagamentos e mês do cancelamento para reembolsos). Um teste automatizado verifica que a receita líquida por modalidade coincide com o balanço do mesmo mês, para que os números apresentados à gestão nunca se contradigam.

**Salas como dado fixo.** As modalidades são representadas por um `enum` e as salas são criadas na inicialização. Isso impede, pela própria estrutura do sistema, o cadastro de salas que não existem na academia.

**Esquema versionado com Flyway.** As tabelas são definidas em scripts SQL numerados, em vez de geradas pelo Hibernate. Assim, a estrutura do banco tem histórico, é revisada no pull request como qualquer código e evolui em produção de forma controlada, sem alterações automáticas.

**Dados de demonstração separados por perfil.** Os dados fictícios ficam no perfil `demo`, que nunca é ativado em produção. Já as salas, que são parte da estrutura do sistema, vêm de uma migration e existem em todos os ambientes.

**H2 no desenvolvimento, PostgreSQL em produção.** O H2 permite clonar e executar o projeto sem instalar nada. Para garantir que essa conveniência não esconda diferenças entre os bancos, a integração contínua executa todos os testes também contra um PostgreSQL real.

## Testes automatizados

O projeto possui 75 testes, organizados em dois níveis:

| Nível | Classes | O que verificam |
|---|---|---|
| Unidade | `AgendamentoTest`, `AulaTest`, `ProdutoTest`, `VendaTest` | As regras implementadas nas entidades, sem Spring e sem banco: cálculo de reembolso (incluindo o limite exato de 3 dias), transições de status, sobreposição de horários, controle de estoque e preço congelado na venda. |
| Integração | `ClienteApiTest`, `AulaApiTest`, `AgendamentoApiTest`, `VendaApiTest`, `FinanceiroApiTest`, `RelatorioApiTest`, `SegurancaApiTest` | Os endpoints com a aplicação completa e o banco H2, por meio do MockMvc e das regras de segurança: códigos HTTP, mensagens de erro, validações, atomicidade da venda, reflexo das operações no balanço mensal e nos relatórios, autenticação e permissões de cada perfil. |

Os testes de integração criam os próprios dados (clientes com CPF único e aulas em dias distintos), de modo que cada teste é independente da ordem de execução e dos demais.

```bash
# Windows
mvnw.cmd test

# Linux / macOS
./mvnw test
```

### Integração contínua

A cada `push` ou pull request na branch `main`, o GitHub Actions compila o projeto e executa todos os testes em um ambiente limpo (Ubuntu com Java 17), conforme o arquivo [`.github/workflows/ci.yml`](.github/workflows/ci.yml). A suíte roda duas vezes, em paralelo: uma com o H2, como no desenvolvimento, e outra com um **PostgreSQL 17 real**, como em produção, o que valida as migrations e as consultas no banco definitivo. Um terceiro job monta a imagem Docker, sobe o `docker compose` completo e executa um teste de fumaça com requisições reais na API em contêiner (autenticação, permissões e consulta ao banco). O selo no topo deste documento indica o resultado da execução mais recente. Alterações que quebrem alguma regra de negócio são identificadas antes de serem incorporadas à branch principal.

## Banco de dados e perfis de execução

O esquema do banco é criado e versionado pelo **Flyway**, a partir de scripts SQL em [`src/main/resources/db/migration`](src/main/resources/db/migration). O Hibernate não altera tabelas (`ddl-auto=none`): toda mudança de estrutura entra como uma nova migration, que fica registrada no histórico do Git e é aplicada da mesma forma em qualquer ambiente.

| Migration | Conteúdo |
|---|---|
| `V1__cria_tabelas.sql` | Tabelas, chaves estrangeiras, restrições de unicidade e índices das consultas mais frequentes |
| `V2__insere_salas.sql` | As quatro salas fixas da academia, que fazem parte da estrutura do sistema |

A aplicação possui três perfis:

| Perfil | Finalidade |
|---|---|
| `dev` | Desenvolvimento: banco H2 em memória e console do H2. Não exige instalação de banco. |
| `demo` | Carrega os dados de demonstração (usuários, clientes, produtos, aulas, agendamentos, venda e lançamentos). |
| `prod` | Produção: PostgreSQL, com conexão definida por variáveis de ambiente. Sem dados de demonstração. |

Sem nenhum perfil informado, a aplicação usa `dev,demo`. Para produção:

```bash
export SPRING_PROFILES_ACTIVE=prod
export DB_URL=jdbc:postgresql://localhost:5432/academia
export DB_USUARIO=academia
export DB_SENHA=********
export ACADEMIA_ADMIN_SENHA=********   # senha do administrador criado no primeiro acesso
./mvnw spring-boot:run
```

No perfil `prod`, nenhuma credencial fica no código: os dados do banco e a senha inicial do administrador vêm do ambiente, e a aplicação não inicia sem eles.

## Executando com Docker

Com o [Docker](https://docs.docker.com/get-docker/) instalado, a API e o banco PostgreSQL sobem com um único comando, sem instalar Java, Maven ou PostgreSQL:

```bash
git clone https://github.com/aaronagapito/academia-api.git
cd academia-api
docker compose up --build
```

A API fica disponível em `http://localhost:8080`, com os usuários de demonstração. Para desligar, use `docker compose down` (os dados do banco são mantidos em um volume; `docker compose down -v` os apaga).

| Arquivo | Função |
|---|---|
| [`Dockerfile`](Dockerfile) | Monta a imagem em duas etapas: compila com o JDK e gera uma imagem final apenas com o JRE e o `.jar`, executada por um usuário sem privilégios de administrador |
| [`docker-compose.yml`](docker-compose.yml) | Sobe o PostgreSQL 17 e a API; a API só inicia quando o banco responde à verificação de saúde |
| [`.env.example`](.env.example) | Modelo das variáveis de ambiente (perfis, credenciais do banco e senha do administrador) |

Por padrão, o compose usa os perfis `prod,demo`, com dados de demonstração para facilitar a avaliação. Para subir o sistema vazio, como em produção, copie o `.env.example` para `.env`, defina `SPRING_PROFILES_ACTIVE=prod` e troque as senhas. O arquivo `.env` está no `.gitignore`.

O estado da aplicação pode ser consultado, sem autenticação, em `http://localhost:8080/actuator/health`.

## Como executar

**Pré-requisito:** Java 17 ou superior. Não é necessário instalar o Maven, pois o projeto inclui o Maven Wrapper.

```bash
# Clonar o repositório
git clone https://github.com/aaronagapito/academia-api.git
cd academia-api

# Executar no Windows
mvnw.cmd spring-boot:run

# Executar no Linux ou macOS
./mvnw spring-boot:run
```

Após a inicialização, a API estará disponível em `http://localhost:8080`. Ao iniciar, a aplicação carrega dados fictícios para demonstração: os dois usuários descritos em [Autenticação e perfis de acesso](#autenticação-e-perfis-de-acesso), três clientes, as quatro salas, quatro aulas marcadas para o dia seguinte, dois agendamentos (um confirmado e um preliminar), sete produtos (um deles abaixo do estoque mínimo), uma venda, a mensalidade de uma cliente e três despesas fixas do mês atual.

| Recurso | Endereço |
|---|---|
| Listagem de clientes | http://localhost:8080/clientes |
| Salas | http://localhost:8080/salas |
| Grade de aulas | http://localhost:8080/aulas |
| Agendamentos | http://localhost:8080/agendamentos |
| Produtos | http://localhost:8080/produtos |
| Vendas | http://localhost:8080/vendas |
| Balanço do mês | http://localhost:8080/balanco |
| Ocupação das salas | http://localhost:8080/relatorios/ocupacao |
| Documentação Swagger | http://localhost:8080/swagger-ui.html |
| Console do banco H2 | http://localhost:8080/h2-console |

Para acessar o console do H2, utilize a JDBC URL `jdbc:h2:mem:academia`, o usuário `sa` e a senha em branco.

## Roteiro de desenvolvimento

| Etapa | Escopo | Situação |
|---|---|---|
| 1 | Gestão de clientes, com validação e tratamento de erros | Concluída |
| 2 | Salas e aulas: quatro salas fixas, grade de horários e prevenção de conflitos | Concluída |
| 3 | Agendamentos: reserva preliminar, confirmação com pagamento, controle de vagas e cancelamento com reembolso | Concluída |
| 4 | Lanchonete e loja: cadastro de produtos, controle de estoque, alerta de reposição e registro de vendas | Concluída |
| 5 | Financeiro: despesas, mensalidades, pendências de pagamento e balanço mensal | Concluída |
| 6.1 | Documentação interativa da API com Swagger/OpenAPI | Concluída |
| 6.2 | Testes automatizados das regras de negócio e dos endpoints | Concluída |
| 6.3 | Integração contínua com GitHub Actions | Concluída |
| 6.4 | Autenticação com perfis de funcionário e administrador (despesas e balanço restritos ao administrador) | Concluída |
| 6.5 | Banco PostgreSQL com versionamento de esquema (Flyway) e perfis de execução | Concluída |
| 6.6 | Empacotamento com Docker e Docker Compose, validado no CI com teste de fumaça | Concluída |
| 7 | Relatórios gerenciais: ocupação das salas, receita por modalidade e comparação entre diárias e mensalidades, além do ranking de produtos mais vendidos | Concluída |

## Autor

**Aaron Araújo Agapito Guedes**
Estudante de Sistemas de Informação na Universidade Federal dos Vales do Jequitinhonha e Mucuri (UFVJM).

[LinkedIn](https://linkedin.com/in/aaronagapito) · [GitHub](https://github.com/aaronagapito)
