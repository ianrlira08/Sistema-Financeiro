# Sistema Financeiro

**Aplicação individual de terminal para gerenciamento de carteiras financeiras, lançamentos e conversão automática de moedas.**

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven&logoColor=white" />
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white" />
  <img src="https://img.shields.io/badge/JDBC-Persistence-007396" />
</p>

---

## 1. Sobre o projeto

O **Sistema Financeiro** é uma aplicação desenvolvida em Java 21 para organizar carteiras financeiras, registrar movimentações de entrada e saída e acompanhar saldos diretamente pelo terminal, com persistência relacional em MySQL via JDBC.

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
| MySQL 8.0 Community | Banco de dados relacional para carteiras e lançamentos |
| JDBC (`mysql-connector-j`) | Conexão, execução de SQL parametrizado e controle transacional |
| `dotenv-java` | Carregamento das configurações locais a partir do arquivo `.env` |
| `org.json` | Leitura e extração dos dados retornados pela API de câmbio |
| Frankfurter API | API de conversão de moedas |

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
```

## 5. Pré-requisitos

- Java 21+
- Maven 3.9+
- MySQL 8+ (localhost:3306; configurado previamente)
- Internet

## 6. Tabelas

```text
|   Tabela   |                                      Função                                      |                                    Colunas principais                                     |
|  carteira  |          Armazena as carteiras financeiras e o saldo atual de cada uma           |                        "id, nome, moeda_padrao, saldo, criado_em"                         |
| lancamento | Registra entradas e saídas vinculadas a uma carteira (1:N com ON DELETE CASCADE) | "id, carteira_id, descricao, tipo, valor, moeda_original, valor_convertido, data_registro"|
```

## 7. Guia do Uso

1. Garanta que o MySQL esteja ativo na porta configurada no `.env` (`padrão localhost:3306`) e que o usuário tenha permissão para criar bancos/tabelas e manipular registros (`CREATE`, `SELECT`, `INSERT`, `UPDATE`).
2. Inicie a aplicação (`Main.java`): `ConexaoFactory.inicializarBanco()` cria o banco (`CREATE DATABASE IF NOT EXISTS`) e as tabelas `carteira` e `lancamento` (`CREATE TABLE IF NOT EXISTS`) caso ainda não existam.
3. Opere pelo menu no terminal:
<<<<<<< HEAD
   - Criar carteira (`1`): grava um registro na tabela `carteira` com o `saldo` inicial e a `moeda_padrao` (ex.: `BRL`, `USD`, `EUR`).
   - istar carteiras (`2`): consulta a tabela carteira para exibir os saldos atualizados.
   - Registrar lançamento (`3`): se `moeda_original` for diferente de `moeda_padrao`, converte o valor via `ConversorMoedaService` para `valor_convertido`; em seguida, insere em `lancamento` e atualiza `saldo` em `carteira` dentro da mesma transação JDBC.
   - Listar lançamentos (`4`): busca na tabela `lancamento` os registros filtrados pelo `carteira_id` informado.

## IMPORTANTE!
O arquivo .env permanece ignorado pelo Git (.gitignore) para não expor credenciais locais no repositório, portanto não vai para o GitHub. Quem for rodar o projeto deve criar o .env localmente antes de executar a aplicação ou modificar o arquivo presente:
  1. Na raiz do projeto, copie o arquivo .env.example e renomeie a cópia para .env.
  2. Revise os valores conforme o ambiente local (especialmente DB_USER e DB_PASSWORD, caso o MySQL utilize outro usuário ou senha):
     ```json[{
     DB_HOST=localhost
     DB_PORT=3306
     DB_NAME=financeiro_poo
     DB_USER=root
     DB_PASSWORD=
     EXCHANGE_API_URL=https://www.frankfurter.app
     ```
=======
    - Criar carteira (`1`): grava um registro na tabela `carteira` com o `saldo` inicial e a `moeda_padrao` (ex.: `BRL`, `USD`, `EUR`).
    - istar carteiras (`2`): consulta a tabela carteira para exibir os saldos atualizados.
    - Registrar lançamento (`3`): se `moeda_original` for diferente de `moeda_padrao`, converte o valor via `ConversorMoedaService` para `valor_convertido`; em seguida, insere em `lancamento` e atualiza `saldo` em `carteira` dentro da mesma transação JDBC.
    - Listar lançamentos (`4`): busca na tabela `lancamento` os registros filtrados pelo `carteira_id` informado.

## IMPORTANTE!
O arquivo .env permanece ignorado pelo Git (.gitignore) para não expor credenciais locais no repositório, portanto não vai para o GitHub. Quem for rodar o projeto deve criar o .env localmente antes de executar a aplicação ou modificar o arquivo presente:
1. Na raiz do projeto, copie o arquivo .env.example e renomeie a cópia para .env.
2. Revise os valores conforme o ambiente local (especialmente DB_USER e DB_PASSWORD, caso o MySQL utilize outro usuário ou senha):
   ```json[{
   DB_HOST=localhost
   DB_PORT=3306
   DB_NAME=financeiro_poo
   DB_USER=root
   DB_PASSWORD=
   EXCHANGE_API_URL=https://www.frankfurter.app
   ```
>>>>>>> 02a64ce (Adicionando opção de remover carteira)
  
