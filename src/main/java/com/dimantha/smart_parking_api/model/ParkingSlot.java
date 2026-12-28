package com.dimantha.smart_parking_api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;

@Entity
@Table(name = "parking_slots")
public class ParkingSlot {

    @Id
    @Column(name = "slot_number", length = 10, nullable = false)
    private String slotNumber;

    @Column(name = "vehicle_number", length = 20, unique = true)
    private String vehicleNumber;

    // Default constructor
    public ParkingSlot() {
    }

    // Getters and Setters
    public String getSlotNumber() {
        return slotNumber;
    }

    public void setSlotNumber(String slotNumber) {
        this.slotNumber = slotNumber;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }
}