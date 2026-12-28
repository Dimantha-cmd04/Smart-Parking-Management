package com.dimantha.smart_parking_api.service;

import com.dimantha.smart_parking_api.model.Vehicle;
import com.dimantha.smart_parking_api.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public Vehicle addVehicle(Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    public Optional<Vehicle> getVehicleByNumber(String vehicleNumber) {
        return vehicleRepository.findById(vehicleNumber);
    }

    public void deleteVehicle(String vehicleNumber) {
        vehicleRepository.deleteById(vehicleNumber);
    }
    public Optional<Vehicle> updateVehicle(String vehicleNumber, Vehicle updatedVehicle) {

        Optional<Vehicle> existingVehicle = vehicleRepository.findById(vehicleNumber);

        if (existingVehicle.isPresent()) {
            Vehicle vehicle = existingVehicle.get();

            vehicle.setOwnerName(updatedVehicle.getOwnerName());
            vehicle.setVehicleType(updatedVehicle.getVehicleType());

            return Optional.of(vehicleRepository.save(vehicle));
        }

        return Optional.empty();
    }
}