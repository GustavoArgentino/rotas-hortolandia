package com.example.demo.model;

import jakarta.persistence.*;

@Entity
public class Node {
    @Id
    private Long id;

    private double latitude;
    private double longitude;

    public Node() {}
    public Node(Long id, double lat, double lon) {
        this.id = id;
        this.latitude = lat;
        this.longitude = lon;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
}