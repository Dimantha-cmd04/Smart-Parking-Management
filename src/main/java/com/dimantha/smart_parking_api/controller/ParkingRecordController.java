package com.dimantha.smart_parking_api.controller;

import com.dimantha.smart_parking_api.model.ParkingRecord;
import com.dimantha.smart_parking_api.service.ParkingRecordService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/parking-records")
public class ParkingRecordController {

    private final ParkingRecordService parkingRecordService;

    public ParkingRecordController(ParkingRecordService parkingRecordService) {
        this.parkingRecordService = parkingRecordService;
    }

    @GetMapping
    public List<ParkingRecord> getAllParkingRecords() {
        return parkingRecordService.getAllParkingRecords();
    }

    @GetMapping("/vehicle/{vehicleNumber}")
    public List<ParkingRecord> getRecordsByVehicleNumber(
            @PathVariable String vehicleNumber) {

        return parkingRecordService.getRecordsByVehicleNumber(vehicleNumber);
    }
    @GetMapping("/statistics")
    public Map<String, Object> getParkingStatistics() {

        Map<String, Object> statistics = new HashMap<>();

        statistics.put("currentlyParked",
                parkingRecordService.getCurrentlyParkedCount());

        statistics.put("completedParking",
                parkingRecordService.getCompletedParkingCount());

        statistics.put("totalRevenue",
                parkingRecordService.getTotalRevenue());

        statistics.put("totalParkingRecords",
                parkingRecordService.getTotalParkingRecords());

        return statistics;
    }
}