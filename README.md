# Sistema Financeiro (M0049)

**Aplicação individual de terminal para gerenciamento de carteiras financeiras, lançamentos e conversão automática de moedas.**

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven&logoColor=white" />
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white" />
  <img src="https://img.shields.io/badge/JDBC-Persistence-007396" />
</p>

---

## 1. Sobre o projeto

O **Sistema Financeiro (M0049)** é uma aplicação desenvolvida em Java 21 para organizar carteiras financeiras, registrar movimentações de entrada e saída e acompanhar saldos diretamente pelo terminal, com persistência relacional em MySQL via JDBC.

O projeto separa a aplicação em camadas bem definidas: modelos de domínio, acesso a dados (`DAO`), regras de negócio e integração externa (`service`) e interface interativa no terminal (`Main`).

Sempre que um lançamento utiliza uma moeda diferente da moeda padrão da carteira, o sistema consulta uma API de câmbio para converter o valor automaticamente antes de atualizar o saldo.

## 2. Objetivos

- Cadastrar e consultar carteiras com moeda padrão e saldo inicial.
- Registrar lançamentos do tipo `ENTRADA` e `SAIDA` com precisão decimal (`BigDecimal`).
- Converter valores automaticamente entre moedas quando necessário.
- Garantir consistência entre o registro do lançamento e a atualização do saldo via transações JDBC (`commit` e `rollback`).
- Aplicar conceitos de Programação Orientada a Objetos, JDBC, variáveis de ambiente com `.env` e versionamento no Git.

## 3. Tecnologias utilizadas

| Tecnologia | Aplicação |
|---|---|
| Java 21 | Linguagem principal e `HttpClient` nativo para requisições HTTP |
| Maven | Gerenciamento de dependências e compilação do projeto |
| MySQL 8.0 | Banco de dados relacional para carteiras e lançamentos |
| JDBC (`mysql-connector-j`) | Conexão, execução de SQL parametrizado e controle transacional |
| `dotenv-java` | Carregamento das configurações locais a partir do arquivo `.env` |
| `org.json` | Leitura e extração dos dados retornados pela API de câmbio |

## 4. Estrutura do projeto

```text
Sistema-Financeiro/
│
├── src/
│   └── main/
│       └── java/
│           └── br/
│               └── edu/
│                   └── poo/
│                       └── m0049/
│                           ├── Main.java
│                           ├── dao/
│                           │   ├── CarteiraDAO.java
│                           │   ├── ConexaoFactory.java
│                           │   └── LancamentoDAO.java
│                           ├── model/
│                           │   ├── Carteira.java
│                           │   ├── Lancamento.java
│                           │   └── TipoLancamento.java
│                           └── service/
│                               ├── ConversorMoedaService.java
│                               └── FinanceiroService.java
│
├── .env.example
├── .gitignore
├── pom.xml
└── README.md
