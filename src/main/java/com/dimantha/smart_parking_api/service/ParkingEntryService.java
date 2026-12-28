package com.dimantha.smart_parking_api.service;

import com.dimantha.smart_parking_api.model.ParkingRecord;
import com.dimantha.smart_parking_api.model.ParkingSlot;
import com.dimantha.smart_parking_api.repository.ParkingRecordRepository;
import com.dimantha.smart_parking_api.repository.ParkingSlotRepository;
import com.dimantha.smart_parking_api.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.time.Duration;

@Service
public class ParkingEntryService {

    private final VehicleRepository vehicleRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final ParkingRecordRepository parkingRecordRepository;

    public ParkingEntryService(
            VehicleRepository vehicleRepository,
            ParkingSlotRepository parkingSlotRepository,
            ParkingRecordRepository parkingRecordRepository) {

        this.vehicleRepository = vehicleRepository;
        this.parkingSlotRepository = parkingSlotRepository;
        this.parkingRecordRepository = parkingRecordRepository;
    }

    @Transactional
    public ParkingRecord parkVehicle(String vehicleNumber) {

        if (!vehicleRepository.existsById(vehicleNumber)) {
            throw new RuntimeException("Vehicle not found!");
        }
        if (parkingSlotRepository.existsByVehicleNumber(vehicleNumber)) {
            throw new RuntimeException("Vehicle is already parked!");
        }

        List<ParkingSlot> slots = parkingSlotRepository.findAll();

        for (ParkingSlot slot : slots) {

            if (slot.getVehicleNumber() == null) {

                slot.setVehicleNumber(vehicleNumber);
                parkingSlotRepository.save(slot);

                ParkingRecord record = new ParkingRecord();
                record.setVehicleNumber(vehicleNumber);
                record.setSlotNumber(slot.getSlotNumber());
                record.setEntryTime(LocalDateTime.now());

                return parkingRecordRepository.save(record);
            }
        }
        throw new RuntimeException("No available parking slots!");
    }
    public java.math.BigDecimal calculateParkingFee(
            LocalDateTime entryTime,
            LocalDateTime exitTime) {

        long hours = Duration.between(entryTime, exitTime).toHours();

        if (Duration.between(entryTime, exitTime).toMinutes() % 60 > 0) {
            hours++;
        }

        if (hours == 0) {
            hours = 1;
        }

        return java.math.BigDecimal.valueOf(hours * 100);
    }
    @Transactional
    public ParkingRecord exitVehicle(String vehicleNumber) {

        ParkingRecord record = parkingRecordRepository
                .findByVehicleNumberAndExitTimeIsNull(vehicleNumber)
                .orElseThrow(() -> new RuntimeException("Vehicle is not currently parked!"));

        LocalDateTime exitTime = LocalDateTime.now();

        java.math.BigDecimal fee = calculateParkingFee(
                record.getEntryTime(),
                exitTime
        );

        record.setExitTime(exitTime);
        record.setPaymentAmount(fee);

        parkingRecordRepository.save(record);

        ParkingSlot slot = parkingSlotRepository.findById(record.getSlotNumber())
                .orElseThrow(() -> new RuntimeException("Parking slot not found!"));

        slot.setVehicleNumber(null);
        parkingSlotRepository.save(slot);

        return record;
    }
}