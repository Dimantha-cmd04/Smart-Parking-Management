
package com.dimantha.smart_parking_api;

import com.dimantha.smart_parking_api.model.ParkingRecord;
import com.dimantha.smart_parking_api.model.ParkingSlot;
import com.dimantha.smart_parking_api.repository.ParkingRecordRepository;
import com.dimantha.smart_parking_api.repository.ParkingSlotRepository;
import com.dimantha.smart_parking_api.repository.VehicleRepository;
import com.dimantha.smart_parking_api.service.ParkingEntryService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParkingEntryServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private ParkingSlotRepository parkingSlotRepository;

    @Mock
    private ParkingRecordRepository parkingRecordRepository;

    @InjectMocks
    private ParkingEntryService parkingEntryService;

    @Test
    void testParkVehicleSuccessfully() {
        String vehicleNumber = "ABC 1234";

        ParkingSlot slot = new ParkingSlot();
        slot.setSlotNumber("A-1");

        ParkingRecord record = new ParkingRecord();

        when(vehicleRepository.existsById(vehicleNumber)).thenReturn(true);
        when(parkingSlotRepository.existsByVehicleNumber(vehicleNumber)).thenReturn(false);
        when(parkingSlotRepository.findAll()).thenReturn(List.of(slot));
        when(parkingRecordRepository.save(any(ParkingRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ParkingRecord result = parkingEntryService.parkVehicle(vehicleNumber);

        assertEquals(vehicleNumber, result.getVehicleNumber());
        assertEquals("A-1", result.getSlotNumber());
        assertNotNull(result.getEntryTime());
        assertEquals(vehicleNumber, slot.getVehicleNumber());

        verify(parkingSlotRepository).save(slot);
        verify(parkingRecordRepository).save(any(ParkingRecord.class));
    }

    @Test
    void testParkVehicleNotFound() {
        when(vehicleRepository.existsById("UNKNOWN")).thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> parkingEntryService.parkVehicle("UNKNOWN")
        );

        assertEquals("Vehicle not found!", exception.getMessage());
        verify(parkingSlotRepository, never()).findAll();
    }

    @Test
    void testParkVehicleAlreadyParked() {
        when(vehicleRepository.existsById("ABC 1234")).thenReturn(true);
        when(parkingSlotRepository.existsByVehicleNumber("ABC 1234"))
                .thenReturn(true);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> parkingEntryService.parkVehicle("ABC 1234")
        );

        assertEquals("Vehicle is already parked!", exception.getMessage());
        verify(parkingSlotRepository, never()).findAll();
    }

    @Test
    void testParkVehicleNoAvailableSlots() {
        when(vehicleRepository.existsById("ABC 1234")).thenReturn(true);
        when(parkingSlotRepository.existsByVehicleNumber("ABC 1234"))
                .thenReturn(false);
        when(parkingSlotRepository.findAll()).thenReturn(List.of());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> parkingEntryService.parkVehicle("ABC 1234")
        );

        assertEquals("No available parking slots!", exception.getMessage());
    }

    @Test
    void testCalculateParkingFee() {
        LocalDateTime entryTime = LocalDateTime.of(2026, 12, 28, 10, 0);
        LocalDateTime exitTime = entryTime.plusHours(2);

        BigDecimal fee = parkingEntryService.calculateParkingFee(
                entryTime, exitTime
        );

        assertEquals(new BigDecimal("200"), fee);
    }

    @Test
    void testCalculateParkingFeePartialHour() {
        LocalDateTime entryTime = LocalDateTime.of(2026, 12, 28, 10, 0);
        LocalDateTime exitTime = entryTime.plusHours(2).plusMinutes(15);

        BigDecimal fee = parkingEntryService.calculateParkingFee(
                entryTime, exitTime
        );

        assertEquals(new BigDecimal("300"), fee);
    }

    @Test
    void testCalculateParkingFeeMinimumOneHour() {
        LocalDateTime entryTime = LocalDateTime.of(2026, 12, 28, 10, 0);
        LocalDateTime exitTime = entryTime.plusMinutes(10);

        BigDecimal fee = parkingEntryService.calculateParkingFee(
                entryTime, exitTime
        );

        assertEquals(new BigDecimal("100"), fee);
    }

    @Test
    void testExitVehicleSuccessfully() {
        String vehicleNumber = "ABC 1234";

        ParkingRecord record = new ParkingRecord();
        record.setVehicleNumber(vehicleNumber);
        record.setSlotNumber("A-1");
        record.setEntryTime(LocalDateTime.now().minusHours(2));

        ParkingSlot slot = new ParkingSlot();
        slot.setSlotNumber("A-1");
        slot.setVehicleNumber(vehicleNumber);

        when(parkingRecordRepository
                .findByVehicleNumberAndExitTimeIsNull(vehicleNumber))
                .thenReturn(Optional.of(record));

        when(parkingSlotRepository.findById("A-1"))
                .thenReturn(Optional.of(slot));

        when(parkingRecordRepository.save(record)).thenReturn(record);

        ParkingRecord result = parkingEntryService.exitVehicle(vehicleNumber);

        assertNotNull(result.getExitTime());
        assertNotNull(result.getPaymentAmount());
        assertTrue(result.getPaymentAmount().compareTo(BigDecimal.ZERO) > 0);
        assertNull(slot.getVehicleNumber());

        verify(parkingRecordRepository).save(record);
        verify(parkingSlotRepository).save(slot);
    }

    @Test
    void testExitVehicleNotCurrentlyParked() {
        when(parkingRecordRepository
                .findByVehicleNumberAndExitTimeIsNull("UNKNOWN"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> parkingEntryService.exitVehicle("UNKNOWN")
        );

        assertEquals(
                "Vehicle is not currently parked!",
                exception.getMessage()
        );
    }
}