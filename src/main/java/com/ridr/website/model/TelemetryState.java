package com.ridr.website.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "telemetry_state")
public class TelemetryState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String bikeName;
    private String bikeModel;
    private double odometerKm;
    private int fuelLevel;
    private double mileageKmpl;
    private int estRangeKm;
    private boolean riding;
    private Instant updatedAt;

    public TelemetryState() {
    }

    public TelemetryState(String bikeName, String bikeModel, double odometerKm, int fuelLevel,
                          double mileageKmpl, int estRangeKm, boolean riding) {
        this.bikeName = bikeName;
        this.bikeModel = bikeModel;
        this.odometerKm = odometerKm;
        this.fuelLevel = fuelLevel;
        this.mileageKmpl = mileageKmpl;
        this.estRangeKm = estRangeKm;
        this.riding = riding;
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getBikeName() { return bikeName; }
    public void setBikeName(String bikeName) { this.bikeName = bikeName; }
    public String getBikeModel() { return bikeModel; }
    public void setBikeModel(String bikeModel) { this.bikeModel = bikeModel; }
    public double getOdometerKm() { return odometerKm; }
    public void setOdometerKm(double odometerKm) { this.odometerKm = odometerKm; }
    public int getFuelLevel() { return fuelLevel; }
    public void setFuelLevel(int fuelLevel) { this.fuelLevel = fuelLevel; }
    public double getMileageKmpl() { return mileageKmpl; }
    public void setMileageKmpl(double mileageKmpl) { this.mileageKmpl = mileageKmpl; }
    public int getEstRangeKm() { return estRangeKm; }
    public void setEstRangeKm(int estRangeKm) { this.estRangeKm = estRangeKm; }
    public boolean isRiding() { return riding; }
    public void setRiding(boolean riding) { this.riding = riding; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
