package com.dimantha.smart_parking_api.controller;

import com.dimantha.smart_parking_api.model.ParkingRecord;
import com.dimantha.smart_parking_api.service.ParkingEntryService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parking")
public class ParkingEntryController {

    private final ParkingEntryService parkingEntryService;

    public ParkingEntryController(ParkingEntryService parkingEntryService) {
        this.parkingEntryService = parkingEntryService;
    }

    @PostMapping("/entry/{vehicleNumber}")
    public ParkingRecord parkVehicle(@PathVariable String vehicleNumber) {
        return parkingEntryService.parkVehicle(vehicleNumber);
    }
    @PostMapping("/exit/{vehicleNumber}")
    public ParkingRecord exitVehicle(@PathVariable String vehicleNumber) {
        return parkingEntryService.exitVehicle(vehicleNumber);
    }
}