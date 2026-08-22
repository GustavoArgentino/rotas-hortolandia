package com.example.demo.dto;

public class PontoRota {
    private Long id;
    private double latitude;
    private double longitude;
    private String nomeRua;          // rua do ponto anterior (segmento)
    private double distancia;        // distância até este ponto
    private double distanciaAcumulada; // distância total acumulada até aqui

    // Construtor original (sem distâncias)
    public PontoRota(Long id, double latitude, double longitude) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.nomeRua = "";
        this.distancia = 0;
        this.distanciaAcumulada = 0;
    }

    // Construtor com distâncias e nome da rua
    public PontoRota(Long id, double latitude, double longitude, String nomeRua, double distancia, double distanciaAcumulada) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.nomeRua = nomeRua;
        this.distancia = distancia;
        this.distanciaAcumulada = distanciaAcumulada;
    }

    public Long getId() { return id; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getNomeRua() { return nomeRua; }
    public double getDistancia() { return distancia; }
    public double getDistanciaAcumulada() { return distanciaAcumulada; }
}