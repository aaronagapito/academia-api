# Academia API

API REST para gestão de uma academia de pequeno porte, desenvolvida em Java 17 com Spring Boot. O projeto cobre o cadastro de clientes e será expandido, em etapas, para aulas, agendamentos, vendas e controle financeiro.

**Status:** em desenvolvimento. A Etapa 1 (gestão de clientes) está concluída. As próximas etapas estão descritas na seção [Roteiro de desenvolvimento](#roteiro-de-desenvolvimento).

---

## Sumário

1. [Contexto](#contexto)
2. [Objetivos](#objetivos)
3. [Tecnologias](#tecnologias)
4. [Arquitetura](#arquitetura)
5. [Modelo de dados](#modelo-de-dados)
6. [Regras de negócio](#regras-de-negócio)
7. [Endpoints](#endpoints)
8. [Tratamento de erros](#tratamento-de-erros)
9. [Decisões técnicas](#decisões-técnicas)
10. [Como executar](#como-executar)
11. [Roteiro de desenvolvimento](#roteiro-de-desenvolvimento)
12. [Autor](#autor)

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
| Persistência | JPA / Hibernate |
| Banco de dados | H2 em memória (ambiente de desenvolvimento) |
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
└── exception     Exceções da aplicação e tratamento centralizado de erros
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

## Regras de negócio

| Código | Regra |
|---|---|
| RN01 | Não é permitido cadastrar dois clientes com o mesmo CPF, inclusive na alteração de um cadastro existente. |
| RN02 | Nome, CPF e plano são obrigatórios. O CPF deve conter exatamente 11 dígitos numéricos e o e-mail, quando informado, deve ter formato válido. |
| RN03 | A exclusão de um cliente é lógica: o registro é marcado como inativo e preservado no banco, para não comprometer o histórico de agendamentos e pagamentos. |
| RN04 | A listagem retorna apenas clientes ativos, em ordem alfabética. |

## Endpoints

URL base: `http://localhost:8080`

| Método | Rota | Descrição | Respostas |
|---|---|---|---|
| `GET` | `/clientes` | Lista os clientes ativos | `200` |
| `GET` | `/clientes/{id}` | Retorna um cliente pelo identificador | `200`, `404` |
| `POST` | `/clientes` | Cadastra um novo cliente | `201`, `400` |
| `PUT` | `/clientes/{id}` | Atualiza os dados de um cliente | `200`, `400`, `404` |
| `DELETE` | `/clientes/{id}` | Desativa um cliente | `204`, `404` |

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

**Banco H2 em memória.** Nesta etapa, o H2 permite executar o projeto sem nenhuma instalação adicional. A migração para PostgreSQL está prevista no roteiro.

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

Após a inicialização, a API estará disponível em `http://localhost:8080`. Ao iniciar, a aplicação carrega três clientes fictícios para fins de demonstração.

| Recurso | Endereço |
|---|---|
| Listagem de clientes | http://localhost:8080/clientes |
| Console do banco H2 | http://localhost:8080/h2-console |

Para acessar o console do H2, utilize a JDBC URL `jdbc:h2:mem:academia`, o usuário `sa` e a senha em branco.

## Roteiro de desenvolvimento

| Etapa | Escopo | Situação |
|---|---|---|
| 1 | Gestão de clientes, com validação e tratamento de erros | Concluída |
| 2 | Salas e aulas: quatro salas fixas, grade de horários e controle de vagas | Planejada |
| 3 | Agendamentos: reserva preliminar, confirmação e cancelamento com regras de reembolso | Planejada |
| 4 | Lanchonete e loja: cadastro de produtos, controle de estoque e registro de vendas | Planejada |
| 5 | Financeiro: receitas, despesas e balanço mensal | Planejada |
| 6 | Infraestrutura: PostgreSQL, Docker, testes automatizados e documentação com Swagger/OpenAPI | Planejada |
| 7 | Relatórios gerenciais: ocupação das salas, receita por modalidade e comparação entre diárias e mensalidades | Planejada |

## Autor

**Aaron Araújo Agapito Guedes**
Estudante de Sistemas de Informação na Universidade Federal dos Vales do Jequitinhonha e Mucuri (UFVJM).

[LinkedIn](https://linkedin.com/in/aaronagapito) · [GitHub](https://github.com/aaronagapito)
