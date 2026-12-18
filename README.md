# 🏋️ Academia API

API REST para o gerenciamento de uma academia em Milho Verde - MG, desenvolvida com **Java 17 e Spring Boot**.

> 🚧 Projeto em desenvolvimento: novas funcionalidades são adicionadas por etapas (veja o [roteiro](#-roteiro)).

## 🎯 O problema

A academia atende moradores e um grande número de turistas. Por isso, trabalha tanto com **mensalidades** quanto com **diárias**, além de ter quatro salas de atividades (spinning, musculação, fit dance e pilates), uma lanchonete e uma pequena loja. Controlar clientes, agendamentos, vendas e o financeiro de forma manual gera retrabalho e erros.

## 💡 A solução

Uma API que centraliza essas informações e aplica as regras de negócio da academia, servindo de base para qualquer tela (site, aplicativo ou painel).

Este projeto é a evolução de um sistema que desenvolvi na disciplina de Programação Orientada a Objetos da UFVJM: a versão original rodava apenas no terminal e salvava dados em JSON. Aqui, o mesmo domínio é reconstruído como uma API REST com banco de dados.

## 🛠️ Tecnologias

| | |
|---|---|
| Linguagem | Java 17 |
| Framework | Spring Boot (Web MVC, Data JPA, Validation) |
| Banco de dados | H2 em memória (desenvolvimento) |
| Build | Maven (Maven Wrapper incluso) |

## 🧱 Organização do código

```
src/main/java/br/com/aaron/academia
├── controller   → recebe as requisições HTTP (endpoints)
├── service      → regras de negócio
├── repository   → acesso ao banco de dados
├── model        → entidades (tabelas)
├── dto          → dados que entram e saem da API
└── exception    → erros personalizados e respostas de erro em JSON
```

**Por que essa divisão?** Cada camada tem uma única responsabilidade. O controller não sabe como os dados são salvos, e o repository não conhece as regras da academia. Isso facilita testar, entender e trocar partes do sistema (por exemplo, o banco de dados) sem mexer no resto.

## ✅ Funcionalidades

### Clientes
| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/clientes` | Lista os clientes ativos, em ordem alfabética |
| `GET` | `/clientes/{id}` | Busca um cliente |
| `POST` | `/clientes` | Cadastra um cliente |
| `PUT` | `/clientes/{id}` | Altera um cliente |
| `DELETE` | `/clientes/{id}` | Desativa um cliente |

**Regras e decisões:**
- O CPF é único: não é possível cadastrar dois clientes com o mesmo CPF.
- Os dados de entrada são validados (nome obrigatório, CPF com 11 dígitos, e-mail válido, plano obrigatório). Em caso de erro, a API responde `400` explicando cada campo.
- A API usa **DTOs** (`ClienteRequest` e `ClienteResponse`) em vez de expor a entidade do banco diretamente.
- O `DELETE` **desativa** o cliente em vez de apagá-lo, para não perder o histórico (agendamentos e pagamentos).

## ▶️ Como rodar

Pré-requisito: **Java 17 ou superior** instalado.

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. Alguns clientes de exemplo já são carregados ao iniciar.

- Teste rápido no navegador: http://localhost:8080/clientes
- Console do banco: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:academia`, usuário `sa`, sem senha)
- Exemplos de todas as requisições: arquivo [`api.http`](api.http)

## 🗺️ Roteiro

- [x] Etapa 1: cadastro de clientes com validação e tratamento de erros
- [ ] Etapa 2: salas e aulas (4 salas fixas, horários e vagas)
- [ ] Etapa 3: agendamentos (preliminar → confirmado, cancelamento com reembolso)
- [ ] Etapa 4: lanchonete e loja (produtos, estoque e vendas)
- [ ] Etapa 5: financeiro (receitas, despesas e balanço mensal)
- [ ] Etapa 6: PostgreSQL, Docker, testes automatizados e documentação com Swagger
- [ ] Etapa 7: relatórios gerenciais (ocupação das salas, receita por modalidade, diária × mensalidade)

## 👤 Autor

**Aaron Araújo Agapito Guedes**, estudante de Sistemas de Informação na UFVJM.
[LinkedIn](https://linkedin.com/in/aaronagapito)
