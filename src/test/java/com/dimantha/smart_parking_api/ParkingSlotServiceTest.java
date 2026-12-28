
package com.dimantha.smart_parking_api;

import com.dimantha.smart_parking_api.model.ParkingSlot;
import com.dimantha.smart_parking_api.repository.ParkingSlotRepository;
import com.dimantha.smart_parking_api.service.ParkingSlotService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParkingSlotServiceTest {

    @Mock
    private ParkingSlotRepository parkingSlotRepository;

    @InjectMocks
    private ParkingSlotService parkingSlotService;

    @Test
    void testGetAllParkingSlots() {
        List<ParkingSlot> slots = List.of(
                new ParkingSlot(),
                new ParkingSlot(),
                new ParkingSlot()
        );

        when(parkingSlotRepository.findAll()).thenReturn(slots);

        List<ParkingSlot> result =
                parkingSlotService.getAllParkingSlots();

        assertEquals(3, result.size());
        verify(parkingSlotRepository).findAll();
    }

    @Test
    void testGetParkingSlotByNumber() {
        ParkingSlot slot = new ParkingSlot();

        when(parkingSlotRepository.findById("A-1"))
                .thenReturn(Optional.of(slot));

        Optional<ParkingSlot> result =
                parkingSlotService.getParkingSlotByNumber("A-1");

        assertTrue(result.isPresent());
        verify(parkingSlotRepository).findById("A-1");
    }

    @Test
    void testGetParkingSlotByNumberNotFound() {
        when(parkingSlotRepository.findById("A-99"))
                .thenReturn(Optional.empty());

        Optional<ParkingSlot> result =
                parkingSlotService.getParkingSlotByNumber("A-99");

        assertTrue(result.isEmpty());
    }
}
