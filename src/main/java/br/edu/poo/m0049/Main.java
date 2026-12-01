package br.edu.poo.m0049;

import io.github.cdimascio.dotenv.Dotenv;

public class Main {
    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();

        String host = dotenv.get("DB_HOST", "localhost");
        String port = dotenv.get("DB_PORT", "3306");
        String dbName = dotenv.get("DB_NAME", "financeiro_poo");
        String user = dotenv.get("DB_USER", "root");

        System.out.println("Ambiente carregado com sucesso!");
        System.out.println("Alvo MySQL: jdbc:mysql://" + host + ":" + port + "/" + dbName + " (usuário: " + user + ")");
    }
}