package com.ridr.website.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "bike_components")
public class BikeComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String componentKey;

    @Column(nullable = false)
    private String name;

    private int kmSinceService;
    private int lifePercent;

    public BikeComponent() {
    }

    public BikeComponent(String componentKey, String name, int kmSinceService, int lifePercent) {
        this.componentKey = componentKey;
        this.name = name;
        this.kmSinceService = kmSinceService;
        this.lifePercent = lifePercent;
    }

    public Long getId() { return id; }
    public String getComponentKey() { return componentKey; }
    public void setComponentKey(String componentKey) { this.componentKey = componentKey; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getKmSinceService() { return kmSinceService; }
    public void setKmSinceService(int kmSinceService) { this.kmSinceService = kmSinceService; }
    public int getLifePercent() { return lifePercent; }
    public void setLifePercent(int lifePercent) { this.lifePercent = lifePercent; }
}
