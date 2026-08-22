package com.example.demo.model;

import jakarta.persistence.*;

@Entity
public class Edge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Node origem;

    @ManyToOne
    private Node destino;

    private double peso;

    private String nomeRua;

    @Column(nullable = false)
    private boolean bloqueada = false;

    // CONSTRUTOR VAZIO - obrigatório pro JPA, não pode faltar
    public Edge() {}

    // construtor usado pelo importador
    public Edge(Node origem, Node destino, double peso, String nomeRua) {
        this.origem = origem;
        this.destino = destino;
        this.peso = peso;
        this.nomeRua = nomeRua;
        this.bloqueada = false;
    }

    public Long getId() { return id; }
    public Node getOrigem() { return origem; }
    public Node getDestino() { return destino; }
    public double getPeso() { return peso; }
    public String getNomeRua() { return nomeRua; }
    public boolean isBloqueada() { return bloqueada; }
    public void setBloqueada(boolean bloqueada) { this.bloqueada = bloqueada; }
}
