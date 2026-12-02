package br.edu.poo.m0049.service;

import br.edu.poo.m0049.dao.CarteiraDAO;
import br.edu.poo.m0049.dao.ConexaoFactory;
import br.edu.poo.m0049.model.Carteira;
import br.edu.poo.m0049.model.Lancamento;
import br.edu.poo.m0049.model.TipoLancamento;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.List;

public class FinanceiroService {
    private final CarteiraDAO carteiraDAO;
    private final ConversorMoedaService conversorMoedaService;

    public FinanceiroService() {
        this.carteiraDAO = new CarteiraDAO();
        this.conversorMoedaService = new ConversorMoedaService();
    }

    public Carteira criarCarteira(String nome, String moedaPadrao, BigDecimal saldoInicial) throws SQLException {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da carteira é obrigatório.");
        }
        String moeda = (moedaPadrao == null || moedaPadrao.isBlank())
                ? "BRL"
                : moedaPadrao.trim().toUpperCase();
        BigDecimal saldo = (saldoInicial != null)
                ? saldoInicial.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        if (saldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O saldo inicial não pode ser negativo.");
        }

        Carteira carteira = new Carteira(nome.trim(), moeda, saldo);
        return carteiraDAO.salvar(carteira);
    }

    public List<Carteira> listarCarteiras() throws SQLException {
        return carteiraDAO.listarTodas();
    }

    public Lancamento registrarLancamento(Long carteiraId, String descricao, TipoLancamento tipo,
                                          BigDecimal valor, String moedaOriginal) throws SQLException {
        if (carteiraId == null) {
            throw new IllegalArgumentException("Informe o ID da carteira.");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("A descrição do lançamento é obrigatória.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("O tipo do lançamento (ENTRADA ou SAIDA) é obrigatório.");
        }
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do lançamento deve ser maior que zero.");
        }

        Carteira carteira = carteiraDAO.buscarPorId(carteiraId)
                .orElseThrow(() -> new IllegalArgumentException("Carteira não encontrada: ID " + carteiraId));

        BigDecimal valorNormalizado = valor.setScale(2, RoundingMode.HALF_UP);
        String moedaOrig = (moedaOriginal == null || moedaOriginal.isBlank())
                ? carteira.getMoedaPadrao()
                : moedaOriginal.trim().toUpperCase();

        BigDecimal valorConvertido = moedaOrig.equalsIgnoreCase(carteira.getMoedaPadrao())
                ? valorNormalizado
                : conversorMoedaService.converter(valorNormalizado, moedaOrig, carteira.getMoedaPadrao());

        BigDecimal saldoAtual = carteira.getSaldo().setScale(2, RoundingMode.HALF_UP);
        BigDecimal novoSaldo = (tipo == TipoLancamento.ENTRADA)
                ? saldoAtual.add(valorConvertido)
                : saldoAtual.subtract(valorConvertido);

        if (tipo == TipoLancamento.SAIDA && novoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                    String.format("Saldo insuficiente na carteira '%s'. Saldo atual: %s %s, Saída: %s %s",
                            carteira.getNome(), saldoAtual, carteira.getMoedaPadrao(),
                            valorConvertido, carteira.getMoedaPadrao())
            );
        }

        String sqlInserirLancamento = """
                INSERT INTO lancamento
                    (carteira_id, descricao, tipo, valor, moeda_original, valor_convertido)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        String sqlAtualizarSaldo = "UPDATE carteira SET saldo = ? WHERE id = ?";

        try (Connection conn = ConexaoFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Lancamento lancamento = new Lancamento(
                        carteiraId,
                        descricao.trim(),
                        tipo,
                        valorNormalizado,
                        moedaOrig,
                        valorConvertido
                );

                try (PreparedStatement stmtLanc = conn.prepareStatement(sqlInserirLancamento, Statement.RETURN_GENERATED_KEYS);
                     PreparedStatement stmtSaldo = conn.prepareStatement(sqlAtualizarSaldo)) {

                    stmtLanc.setLong(1, lancamento.getCarteiraId());
                    stmtLanc.setString(2, lancamento.getDescricao());
                    stmtLanc.setString(3, lancamento.getTipo().name());
                    stmtLanc.setBigDecimal(4, lancamento.getValor());
                    stmtLanc.setString(5, lancamento.getMoedaOriginal());
                    stmtLanc.setBigDecimal(6, lancamento.getValorConvertido());
                    stmtLanc.executeUpdate();

                    try (ResultSet keys = stmtLanc.getGeneratedKeys()) {
                        if (keys.next()) {
                            lancamento.setId(keys.getLong(1));
                        }
                    }

                    stmtSaldo.setBigDecimal(1, novoSaldo);
                    stmtSaldo.setLong(2, carteiraId);
                    stmtSaldo.executeUpdate();

                    conn.commit();
                    carteira.setSaldo(novoSaldo);
                    return lancamento;
                }
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                if (e instanceof RuntimeException runtimeEx) {
                    throw runtimeEx;
                }
                throw new IllegalStateException("Falha ao registrar lançamento: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Lancamento> listarLancamentosPorCarteira(Long carteiraId) throws SQLException {
        if (carteiraId == null) {
            throw new IllegalArgumentException("Informe o ID da carteira.");
        }
        return new br.edu.poo.m0049.dao.LancamentoDAO().listarPorCarteira(carteiraId);
    }

    public boolean excluirCarteira(Long carteiraId) throws SQLException {
        if (carteiraId == null) {
            throw new IllegalArgumentException("Informe o ID da carteira.");
        }

        carteiraDAO.buscarPorId(carteiraId)
                .orElseThrow(() -> new IllegalArgumentException("Carteira não encontrada: ID " + carteiraId));

        return carteiraDAO.excluirPorId(carteiraId);
    }
}