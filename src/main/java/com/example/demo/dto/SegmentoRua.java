package com.example.demo.dto;

public class SegmentoRua {
    private Long origemId;
    private Long destinoId;
    private double latOrigem;
    private double lonOrigem;
    private double latDestino;
    private double lonDestino;
    private String nomeRua;
    private boolean bloqueada;

    public SegmentoRua(Long origemId, Long destinoId, double latOrigem, double lonOrigem,
                        double latDestino, double lonDestino, String nomeRua, boolean bloqueada) {
        this.origemId = origemId;
        this.destinoId = destinoId;
        this.latOrigem = latOrigem;
        this.lonOrigem = lonOrigem;
        this.latDestino = latDestino;
        this.lonDestino = lonDestino;
        this.nomeRua = nomeRua;
        this.bloqueada = bloqueada;
    }

    public Long getOrigemId() { return origemId; }
    public Long getDestinoId() { return destinoId; }
    public double getLatOrigem() { return latOrigem; }
    public double getLonOrigem() { return lonOrigem; }
    public double getLatDestino() { return latDestino; }
    public double getLonDestino() { return lonDestino; }
    public String getNomeRua() { return nomeRua; }
    public boolean isBloqueada() { return bloqueada; }
}
