package com.wellcheck.model;

import jakarta.persistence.*;

@Entity
@Table(name = "wc_relief_centres")
public class ReliefCentre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String address;
    private Integer capacity;
    private Integer occupied;
    private Integer beds;
    private String food;
    private String medical;
    private String contact;
    private Double lat;
    private Double lng;
    private String status = "Operational";

    public ReliefCentre() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Integer getOccupied() { return occupied; }
    public void setOccupied(Integer occupied) { this.occupied = occupied; }
    public Integer getBeds() { return beds; }
    public void setBeds(Integer beds) { this.beds = beds; }
    public String getFood() { return food; }
    public void setFood(String food) { this.food = food; }
    public String getMedical() { return medical; }
    public void setMedical(String medical) { this.medical = medical; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }
    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
