package br.edu.poo.m0049;

import br.edu.poo.m0049.dao.ConexaoFactory;
import br.edu.poo.m0049.model.Carteira;
import br.edu.poo.m0049.model.Lancamento;
import br.edu.poo.m0049.model.TipoLancamento;
import br.edu.poo.m0049.service.FinanceiroService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        try {
            ConexaoFactory.inicializarBanco();
        } catch (SQLException e) {
            System.err.println("Erro ao inicializar o banco de dados: " + e.getMessage());
            return;
        }

        FinanceiroService financeiroService = new FinanceiroService();
        Scanner scanner = new Scanner(System.in);

        boolean executando = true;
        while (executando) {
            exibirMenu();
            String opcao = scanner.nextLine().trim();

            try {
                switch (opcao) {
                    case "1" -> criarCarteira(scanner, financeiroService);
                    case "2" -> listarCarteiras(financeiroService);
                    case "3" -> registrarLancamento(scanner, financeiroService);
                    case "4" -> listarLancamentos(scanner, financeiroService);
                    case "5" -> excluirCarteira(scanner, financeiroService);
                    case "0" -> {
                        executando = false;
                        System.out.println("Encerrando aplicação financeira. Até mais!");
                    }
                    default -> System.out.println("Opção inválida. Escolha uma opção do menu.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.err.println("Atenção: " + e.getMessage());
            } catch (SQLException e) {
                System.err.println("Erro de banco de dados: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static void exibirMenu() {
        System.out.println("\n=== SISTEMA FINANCEIRO ===");
        System.out.println("1 - Criar carteira");
        System.out.println("2 - Listar carteiras e saldos");
        System.out.println("3 - Registrar lançamento (ENTRADA / SAIDA)");
        System.out.println("4 - Listar lançamentos de uma carteira");
        System.out.println("5 - Excluir carteira");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");
    }

    private static void criarCarteira(Scanner scanner, FinanceiroService service) throws SQLException {
        System.out.print("Nome da carteira: ");
        String nome = scanner.nextLine();

        System.out.print("Moeda padrão (ex.: BRL, USD, EUR) [padrão BRL]: ");
        String moeda = scanner.nextLine().toUpperCase();
        if (moeda.isBlank()) {
            moeda = "BRL";
        }

        System.out.print("Saldo inicial (ex.: 1000.00): ");
        BigDecimal saldoInicial = lerBigDecimal(scanner);

        Carteira criada = service.criarCarteira(nome, moeda, saldoInicial);
        System.out.println("Carteira criada com sucesso: " + criada);
    }

    private static void listarCarteiras(FinanceiroService service) throws SQLException {
        List<Carteira> carteiras = service.listarCarteiras();
        if (carteiras.isEmpty()) {
            System.out.println("Nenhuma carteira cadastrada ainda.");
            return;
        }
        System.out.println("\n--- Carteiras Cadastradas ---");
        for (Carteira c : carteiras) {
            System.out.println(c);
        }
    }

    private static void registrarLancamento(Scanner scanner, FinanceiroService service) throws SQLException {
        listarCarteiras(service);
        System.out.print("ID da carteira: ");
        Long carteiraId = lerLong(scanner);

        System.out.print("Tipo (ENTRADA ou SAIDA): ");
        String tipoStr = scanner.nextLine().trim().toUpperCase();
        TipoLancamento tipo = TipoLancamento.valueOf(tipoStr);

        System.out.print("Descrição: ");
        String descricao = scanner.nextLine();

        System.out.print("Valor: ");
        BigDecimal valor = lerBigDecimal(scanner);

        System.out.print("Moeda original (ex.: BRL, USD, EUR): ");
        String moedaOriginal = scanner.nextLine().toUpperCase();

        Lancamento lancamento = service.registrarLancamento(
                carteiraId, descricao, tipo, valor, moedaOriginal
        );
        System.out.println("Lançamento registrado com sucesso: " + lancamento);
    }

    private static void listarLancamentos(Scanner scanner, FinanceiroService service) throws SQLException {
        listarCarteiras(service);
        System.out.print("ID da carteira para ver os lançamentos: ");
        Long carteiraId = lerLong(scanner);

        List<Lancamento> lancamentos = service.listarLancamentosPorCarteira(carteiraId);
        if (lancamentos.isEmpty()) {
            System.out.println("Nenhum lançamento encontrado para esta carteira.");
            return;
        }
        System.out.println("\n--- Lançamentos da Carteira #" + carteiraId + " ---");
        for (Lancamento l : lancamentos) {
            System.out.println(l);
        }
    }

    private static void excluirCarteira(Scanner scanner, FinanceiroService service) throws SQLException {
        listarCarteiras(service);
        System.out.print("ID da carteira que deseja excluir: ");
        Long carteiraId = lerLong(scanner);

        System.out.print("Confirma a exclusão da carteira #" + carteiraId + " e de seus lançamentos? (s/N): ");
        String confirmacao = scanner.nextLine().trim().toLowerCase();

        if (!confirmacao.equals("s") && !confirmacao.equals("sim")) {
            System.out.println("Exclusão cancelada.");
            return;
        }

        boolean removida = service.excluirCarteira(carteiraId);
        if (removida) {
            System.out.println("Carteira #" + carteiraId + " excluída com sucesso.");
        } else {
            System.out.println("Não foi possível excluir a carteira #" + carteiraId + ".");
        }
    }

    private static BigDecimal lerBigDecimal(Scanner scanner) {
        String entrada = scanner.nextLine().trim().replace(",", ".");
        return new BigDecimal(entrada);
    }

    private static Long lerLong(Scanner scanner) {
        String entrada = scanner.nextLine().trim();
        return Long.parseLong(entrada);
    }
}
