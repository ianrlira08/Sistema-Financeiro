package br.edu.poo.m0049.dao;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoFactory {
    private static final Dotenv DOTENV = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    private static final String HOST = getConfig("DB_HOST", "localhost");
    private static final String PORT = getConfig("DB_PORT", "3306");
    private static final String DB_NAME = getConfig("DB_NAME", "financeiro_poo");
    private static final String USER = getConfig("DB_USER", "root");
    private static final String PASSWORD = getConfig("DB_PASSWORD", "");

    private static final String PARAMS = "useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String SERVER_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/?" + PARAMS;
    private static final String DB_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME + "?" + PARAMS;

    private ConexaoFactory() {
    }

    private static String getConfig(String key, String fallback) {
        String envValue = System.getenv(key);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }
        String dotenvValue = DOTENV.get(key);
        if (dotenvValue != null && !dotenvValue.isBlank()) {
            return dotenvValue;
        }
        return fallback;
    }

    public static void inicializarBanco() throws SQLException {
        try (Connection connServidor = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
             Statement stmt = connServidor.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + DB_NAME + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }

        String sqlCarteira = """
                CREATE TABLE IF NOT EXISTS carteira (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    nome VARCHAR(100) NOT NULL,
                    moeda_padrao VARCHAR(10) NOT NULL DEFAULT 'BRL',
                    saldo DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
                    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """;

        String sqlLancamento = """
                CREATE TABLE IF NOT EXISTS lancamento (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    carteira_id BIGINT NOT NULL,
                    descricao VARCHAR(200) NOT NULL,
                    tipo ENUM('ENTRADA', 'SAIDA') NOT NULL,
                    valor DECIMAL(15, 2) NOT NULL,
                    moeda_original VARCHAR(10) NOT NULL DEFAULT 'BRL',
                    valor_convertido DECIMAL(15, 2) NOT NULL,
                    data_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_lancamento_carteira
                        FOREIGN KEY (carteira_id) REFERENCES carteira(id)
                        ON DELETE CASCADE
                )
                """;

        try (Connection connBanco = getConnection();
             Statement stmt = connBanco.createStatement()) {
            stmt.execute(sqlCarteira);
            stmt.execute(sqlLancamento);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASSWORD);
    }
}