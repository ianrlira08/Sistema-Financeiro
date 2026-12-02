package br.edu.poo.m0049.dao;

import br.edu.poo.m0049.model.Lancamento;
import br.edu.poo.m0049.model.TipoLancamento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LancamentoDAO {

    public Lancamento salvar(Lancamento lancamento) throws SQLException {
        String sql = """
                INSERT INTO lancamento
                    (carteira_id, descricao, tipo, valor, moeda_original, valor_convertido)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexaoFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, lancamento.getCarteiraId());
            stmt.setString(2, lancamento.getDescricao());
            stmt.setString(3, lancamento.getTipo().name());
            stmt.setBigDecimal(4, lancamento.getValor());
            stmt.setString(5, lancamento.getMoedaOriginal());
            stmt.setBigDecimal(6, lancamento.getValorConvertido());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    lancamento.setId(keys.getLong(1));
                }
            }
            return lancamento;
        }
    }

    public List<Lancamento> listarPorCarteira(Long carteiraId) throws SQLException {
        String sql = """
                SELECT id, carteira_id, descricao, tipo, valor, moeda_original, valor_convertido, data_registro
                FROM lancamento
                WHERE carteira_id = ?
                ORDER BY data_registro DESC, id DESC
                """;
        List<Lancamento> lista = new ArrayList<>();

        try (Connection conn = ConexaoFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, carteiraId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearLancamento(rs));
                }
            }
        }
        return lista;
    }

    public void excluir(Long id) throws SQLException {
        String sql = "DELETE FROM lancamento WHERE id = ?";

        try (Connection conn = ConexaoFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    private Lancamento mapearLancamento(ResultSet rs) throws SQLException {
        Lancamento l = new Lancamento();
        l.setId(rs.getLong("id"));
        l.setCarteiraId(rs.getLong("carteira_id"));
        l.setDescricao(rs.getString("descricao"));
        l.setTipo(TipoLancamento.valueOf(rs.getString("tipo")));
        l.setValor(rs.getBigDecimal("valor"));
        l.setMoedaOriginal(rs.getString("moeda_original"));
        l.setValorConvertido(rs.getBigDecimal("valor_convertido"));
        Timestamp ts = rs.getTimestamp("data_registro");
        if (ts != null) {
            l.setDataRegistro(ts.toLocalDateTime());
        }
        return l;
    }
}