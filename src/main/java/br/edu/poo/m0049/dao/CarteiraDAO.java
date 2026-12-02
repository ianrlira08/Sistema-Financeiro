package br.edu.poo.m0049.dao;

import br.edu.poo.m0049.model.Carteira;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CarteiraDAO {

    public Carteira salvar(Carteira carteira) throws SQLException {
        String sql = "INSERT INTO carteira (nome, moeda_padrao, saldo) VALUES (?, ?, ?)";

        try (Connection conn = ConexaoFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, carteira.getNome());
            stmt.setString(2, carteira.getMoedaPadrao());
            stmt.setBigDecimal(3, carteira.getSaldo());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    carteira.setId(keys.getLong(1));
                }
            }
            return carteira;
        }
    }

    public List<Carteira> listarTodas() throws SQLException {
        String sql = "SELECT id, nome, moeda_padrao, saldo, criado_em FROM carteira ORDER BY id";
        List<Carteira> carteiras = new ArrayList<>();

        try (Connection conn = ConexaoFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                carteiras.add(mapearCarteira(rs));
            }
        }
        return carteiras;
    }

    public Optional<Carteira> buscarPorId(Long id) throws SQLException {
        String sql = "SELECT id, nome, moeda_padrao, saldo, criado_em FROM carteira WHERE id = ?";

        try (Connection conn = ConexaoFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearCarteira(rs));
                }
            }
        }
        return Optional.empty();
    }

    public void atualizarSaldo(Long carteiraId, BigDecimal novoSaldo) throws SQLException {
        String sql = "UPDATE carteira SET saldo = ? WHERE id = ?";

        try (Connection conn = ConexaoFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBigDecimal(1, novoSaldo);
            stmt.setLong(2, carteiraId);
            stmt.executeUpdate();
        }
    }

    public void atualizar(Carteira carteira) throws SQLException {
        String sql = "UPDATE carteira SET nome = ?, moeda_padrao = ?, saldo = ? WHERE id = ?";

        try (Connection conn = ConexaoFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, carteira.getNome());
            stmt.setString(2, carteira.getMoedaPadrao());
            stmt.setBigDecimal(3, carteira.getSaldo());
            stmt.setLong(4, carteira.getId());
            stmt.executeUpdate();
        }
    }

    public void excluir(Long id) throws SQLException {
        String sql = "DELETE FROM carteira WHERE id = ?";

        try (Connection conn = ConexaoFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    private Carteira mapearCarteira(ResultSet rs) throws SQLException {
        Carteira c = new Carteira();
        c.setId(rs.getLong("id"));
        c.setNome(rs.getString("nome"));
        c.setMoedaPadrao(rs.getString("moeda_padrao"));
        c.setSaldo(rs.getBigDecimal("saldo"));
        Timestamp ts = rs.getTimestamp("criado_em");
        if (ts != null) {
            c.setCriadoEm(ts.toLocalDateTime());
        }
        return c;
    }

    public boolean excluirPorId(Long id) throws SQLException {
        String sql = "DELETE FROM carteira WHERE id = ?";

        try (Connection conn = ConexaoFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            int linhasAfetadas = stmt.executeUpdate();
            return linhasAfetadas > 0;
        }
    }
}