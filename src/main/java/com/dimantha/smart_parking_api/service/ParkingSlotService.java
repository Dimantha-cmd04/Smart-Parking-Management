package com.dimantha.smart_parking_api.service;

import com.dimantha.smart_parking_api.model.ParkingSlot;
import com.dimantha.smart_parking_api.repository.ParkingSlotRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ParkingSlotService {

    private final ParkingSlotRepository parkingSlotRepository;

    public ParkingSlotService(ParkingSlotRepository parkingSlotRepository) {
        this.parkingSlotRepository = parkingSlotRepository;
    }

    public List<ParkingSlot> getAllParkingSlots() {
        return parkingSlotRepository.findAll();
    }

    public Optional<ParkingSlot> getParkingSlotByNumber(String slotNumber) {
        return parkingSlotRepository.findById(slotNumber);
    }
}