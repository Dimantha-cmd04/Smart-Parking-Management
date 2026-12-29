package com.dimantha.smart_parking_api.controller;

import com.dimantha.smart_parking_api.model.Vehicle;
import com.dimantha.smart_parking_api.service.VehicleService;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import java.util.List;
import java.util.Optional;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/vehicles")
@Tag(name = "Vehicle Management",
        description = "APIs for managing registered vehicles")

public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }
    @Operation(
            summary = "Register a new vehicle",
            description = "Adds a new vehicle to the parking management system"
    )

    @PostMapping
    public Vehicle addVehicle(@Valid @RequestBody Vehicle vehicle) {
        return vehicleService.addVehicle(vehicle);
    }

    @Operation(
            summary = "Get all vehicles",
            description = "Retrieves a list of all registered vehicles"
    )

    @GetMapping
    public List<Vehicle> getAllVehicles() {
        return vehicleService.getAllVehicles();
    }

    @Operation(
            summary = "Get vehicle by number",
            description = "Finds a registered vehicle using its vehicle registration number"
    )

    @GetMapping("/{vehicleNumber}")
    public Optional<Vehicle> getVehicleByNumber(
            @PathVariable("vehicleNumber") String vehicleNumber) {
        return vehicleService.getVehicleByNumber(vehicleNumber);
    }

    @Operation(
            summary = "Delete a vehicle",
            description = "Deletes a registered vehicle using its vehicle number"
    )

    @DeleteMapping("/{vehicleNumber}")
    public void deleteVehicle(
            @PathVariable("vehicleNumber") String vehicleNumber) {
        vehicleService.deleteVehicle(vehicleNumber);
    }

    @Operation(
            summary = "Update vehicle details",
            description = "Updates the owner name and vehicle type of a registered vehicle"
    )

    @PutMapping("/{vehicleNumber}")
    public Optional<Vehicle> updateVehicle(
            @PathVariable("vehicleNumber") String vehicleNumber,
            @RequestBody Vehicle updatedVehicle) {

        return vehicleService.updateVehicle(vehicleNumber, updatedVehicle);
    }
}