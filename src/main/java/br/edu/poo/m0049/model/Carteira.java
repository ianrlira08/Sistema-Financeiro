package br.edu.poo.m0049.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Carteira {
    private Long id;
    private String nome;
    private String moedaPadrao;
    private BigDecimal saldo;
    private LocalDateTime criadoEm;

    public Carteira() {
        this.moedaPadrao = "BRL";
        this.saldo = BigDecimal.ZERO;
    }

    public Carteira(String nome, String moedaPadrao, BigDecimal saldo) {
        this.nome = nome;
        this.moedaPadrao = moedaPadrao;
        this.saldo = saldo != null ? saldo : BigDecimal.ZERO;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getMoedaPadrao() {
        return moedaPadrao;
    }

    public void setMoedaPadrao(String moedaPadrao) {
        this.moedaPadrao = moedaPadrao;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    @Override
    public String toString() {
        return String.format("Carteira #%d | %s (%s) | Saldo: %s",
                id, nome, moedaPadrao, saldo);
    }
}