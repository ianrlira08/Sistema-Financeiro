package br.edu.poo.m0049.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Lancamento {
    private Long id;
    private Long carteiraId;
    private String descricao;
    private TipoLancamento tipo;
    private BigDecimal valor;
    private String moedaOriginal;
    private BigDecimal valorConvertido;
    private LocalDateTime dataRegistro;

    public Lancamento() {
        this.moedaOriginal = "BRL";
        this.valor = BigDecimal.ZERO;
        this.valorConvertido = BigDecimal.ZERO;
    }

    public Lancamento(Long carteiraId, String descricao, TipoLancamento tipo,
                      BigDecimal valor, String moedaOriginal, BigDecimal valorConvertido) {
        this.carteiraId = carteiraId;
        this.descricao = descricao;
        this.tipo = tipo;
        this.valor = valor;
        this.moedaOriginal = moedaOriginal;
        this.valorConvertido = valorConvertido;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCarteiraId() {
        return carteiraId;
    }

    public void setCarteiraId(Long carteiraId) {
        this.carteiraId = carteiraId;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public TipoLancamento getTipo() {
        return tipo;
    }

    public void setTipo(TipoLancamento tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getMoedaOriginal() {
        return moedaOriginal;
    }

    public void setMoedaOriginal(String moedaOriginal) {
        this.moedaOriginal = moedaOriginal;
    }

    public BigDecimal getValorConvertido() {
        return valorConvertido;
    }

    public void setValorConvertido(BigDecimal valorConvertido) {
        this.valorConvertido = valorConvertido;
    }

    public LocalDateTime getDataRegistro() {
        return dataRegistro;
    }

    public void setDataRegistro(LocalDateTime dataRegistro) {
        this.dataRegistro = dataRegistro;
    }

    @Override
    public String toString() {
        return String.format("Lancamento #%d [Carteira %d] | %s | %s: %s (%s -> %s)",
                id, carteiraId, tipo, descricao, valor, moedaOriginal, valorConvertido);
    }
}