package br.edu.poo.m0049.service;

import io.github.cdimascio.dotenv.Dotenv;
import org.json.JSONObject;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class ConversorMoedaService {
    private static final String DEFAULT_BASE_URL = "https://api.frankfurter.app";

    private final HttpClient httpClient;
    private final String baseUrl;

    public ConversorMoedaService() {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();

        String envUrl = System.getenv("EXCHANGE_API_URL");
        String dotenvUrl = dotenv.get("EXCHANGE_API_URL");

        String configurada = (envUrl != null && !envUrl.isBlank()) ? envUrl : dotenvUrl;
        this.baseUrl = (configurada != null && !configurada.isBlank())
                ? configurada.replaceAll("/+$", "")
                : DEFAULT_BASE_URL;

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public BigDecimal converter(BigDecimal valor, String moedaOrigem, String moedaDestino) {
        if (valor == null) {
            throw new IllegalArgumentException("O valor para conversão não pode ser nulo.");
        }
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O valor para conversão não pode ser negativo.");
        }

        String origem = normalizarMoeda(moedaOrigem);
        String destino = normalizarMoeda(moedaDestino);

        if (valor.compareTo(BigDecimal.ZERO) == 0 || origem.equals(destino)) {
            return valor.setScale(2, RoundingMode.HALF_UP);
        }

        String url = String.format(
                "%s/latest?amount=%s&from=%s&to=%s",
                baseUrl,
                URLEncoder.encode(valor.toPlainString(), StandardCharsets.UTF_8),
                URLEncoder.encode(origem, StandardCharsets.UTF_8),
                URLEncoder.encode(destino, StandardCharsets.UTF_8)
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Falha na API de câmbio. HTTP status: " + response.statusCode());
            }

            JSONObject json = new JSONObject(response.body());
            if (!json.has("rates") || !json.getJSONObject("rates").has(destino)) {
                throw new IllegalStateException("Moeda de destino não encontrada na resposta da API: " + destino);
            }

            double convertido = json.getJSONObject("rates").getDouble(destino);
            return BigDecimal.valueOf(convertido).setScale(2, RoundingMode.HALF_UP);
        } catch (IOException e) {
            throw new IllegalStateException("Erro de rede ao consultar a API de câmbio: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Consulta à API de câmbio interrompida.", e);
        }
    }

    private String normalizarMoeda(String moeda) {
        if (moeda == null || moeda.isBlank()) {
            throw new IllegalArgumentException("Código da moeda não pode ser vazio.");
        }
        return moeda.trim().toUpperCase();
    }
}