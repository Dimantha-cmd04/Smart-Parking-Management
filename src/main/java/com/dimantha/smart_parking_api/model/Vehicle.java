package com.dimantha.smart_parking_api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @NotBlank(message = "Vehicle number is required!")
    @Column(name = "vehicle_number", length = 20, nullable = false)
    private String vehicleNumber;

    @NotBlank(message = "Owner name is required!")
    @Column(name = "owner_name", length = 100, nullable = false)
    private String ownerName;

    @NotBlank(message = "Vehicle type is required!")
    @Column(name = "vehicle_type", length = 30, nullable = false)
    private String vehicleType;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // Default constructor
    public Vehicle() {
    }

    // Getters and Setters
    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

}
