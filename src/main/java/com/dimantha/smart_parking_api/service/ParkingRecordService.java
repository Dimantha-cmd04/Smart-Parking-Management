package com.dimantha.smart_parking_api.service;

import com.dimantha.smart_parking_api.model.ParkingRecord;
import com.dimantha.smart_parking_api.repository.ParkingRecordRepository;
import com.dimantha.smart_parking_api.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ParkingRecordService {

    private final ParkingRecordRepository parkingRecordRepository;
    private final VehicleRepository vehicleRepository;

    public ParkingRecordService(
            ParkingRecordRepository parkingRecordRepository,
            VehicleRepository vehicleRepository) {

        this.parkingRecordRepository = parkingRecordRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public List<ParkingRecord> getAllParkingRecords() {
        return parkingRecordRepository.findAll();
    }

    public List<ParkingRecord> getRecordsByVehicleNumber(String vehicleNumber) {

        if (!vehicleRepository.existsById(vehicleNumber)) {
            throw new RuntimeException("Vehicle not found!");
        }

        return parkingRecordRepository.findByVehicleNumber(vehicleNumber);
    }

    public long getCurrentlyParkedCount() {
        return parkingRecordRepository.countByExitTimeIsNull();
    }

    public long getCompletedParkingCount() {
        return parkingRecordRepository.countByExitTimeIsNotNull();
    }

    public BigDecimal getTotalRevenue() {
        return parkingRecordRepository.getTotalRevenue();
    }

    public long getTotalParkingRecords() {
        return parkingRecordRepository.count();
    }
}