package com.wellcheck.model;

import jakarta.persistence.*;

@Entity
@Table(name = "wc_road_conditions")
public class RoadCondition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String road;
    private String status; // Closed, Blocked, Restricted, Open
    private String cause;
    private String alternate;
    private Double lat;
    private Double lng;

    public RoadCondition() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRoad() { return road; }
    public void setRoad(String road) { this.road = road; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCause() { return cause; }
    public void setCause(String cause) { this.cause = cause; }
    public String getAlternate() { return alternate; }
    public void setAlternate(String alternate) { this.alternate = alternate; }
    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }
    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }
}
