
package com.dimantha.smart_parking_api;

import com.dimantha.smart_parking_api.model.ParkingRecord;
import com.dimantha.smart_parking_api.repository.ParkingRecordRepository;
import com.dimantha.smart_parking_api.repository.VehicleRepository;
import com.dimantha.smart_parking_api.service.ParkingRecordService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParkingRecordServiceTest {

    @Mock
    private ParkingRecordRepository parkingRecordRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private ParkingRecordService parkingRecordService;

    @Test
    void testGetAllParkingRecords() {
        List<ParkingRecord> records = List.of(
                new ParkingRecord(),
                new ParkingRecord()
        );

        when(parkingRecordRepository.findAll()).thenReturn(records);

        List<ParkingRecord> result =
                parkingRecordService.getAllParkingRecords();

        assertEquals(2, result.size());
        verify(parkingRecordRepository).findAll();
    }

    @Test
    void testGetRecordsByVehicleNumber() {
        String vehicleNumber = "ABC 1234";

        when(vehicleRepository.existsById(vehicleNumber)).thenReturn(true);

        List<ParkingRecord> records = List.of(new ParkingRecord());

        when(parkingRecordRepository.findByVehicleNumber(vehicleNumber))
                .thenReturn(records);

        List<ParkingRecord> result =
                parkingRecordService.getRecordsByVehicleNumber(vehicleNumber);

        assertEquals(1, result.size());
        verify(vehicleRepository).existsById(vehicleNumber);
        verify(parkingRecordRepository).findByVehicleNumber(vehicleNumber);
    }

    @Test
    void testGetRecordsByVehicleNumberNotFound() {
        String vehicleNumber = "UNKNOWN";

        when(vehicleRepository.existsById(vehicleNumber)).thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> parkingRecordService.getRecordsByVehicleNumber(vehicleNumber)
        );

        assertEquals("Vehicle not found!", exception.getMessage());

        verify(parkingRecordRepository, never())
                .findByVehicleNumber(anyString());
    }

    @Test
    void testGetCurrentlyParkedCount() {
        when(parkingRecordRepository.countByExitTimeIsNull()).thenReturn(3L);

        long result = parkingRecordService.getCurrentlyParkedCount();

        assertEquals(3L, result);
    }

    @Test
    void testGetCompletedParkingCount() {
        when(parkingRecordRepository.countByExitTimeIsNotNull()).thenReturn(7L);

        long result = parkingRecordService.getCompletedParkingCount();

        assertEquals(7L, result);
    }

    @Test
    void testGetTotalRevenue() {
        BigDecimal revenue = new BigDecimal("1500.00");

        when(parkingRecordRepository.getTotalRevenue()).thenReturn(revenue);

        BigDecimal result = parkingRecordService.getTotalRevenue();

        assertEquals(revenue, result);
    }

    @Test
    void testGetTotalParkingRecords() {
        when(parkingRecordRepository.count()).thenReturn(10L);

        long result = parkingRecordService.getTotalParkingRecords();

        assertEquals(10L, result);
    }
}