package com.dimantha.smart_parking_api.controller;

import com.dimantha.smart_parking_api.model.ParkingSlot;
import com.dimantha.smart_parking_api.service.ParkingSlotService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/parking-slots")
public class ParkingSlotController {

    private final ParkingSlotService parkingSlotService;

    public ParkingSlotController(ParkingSlotService parkingSlotService) {
        this.parkingSlotService = parkingSlotService;
    }

    @GetMapping
    public List<ParkingSlot> getAllParkingSlots() {
        return parkingSlotService.getAllParkingSlots();
    }

    @GetMapping("/{slotNumber}")
    public Optional<ParkingSlot> getParkingSlotByNumber(
            @PathVariable String slotNumber) {
        return parkingSlotService.getParkingSlotByNumber(slotNumber);
    }
}