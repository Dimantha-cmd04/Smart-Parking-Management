
package com.dimantha.smart_parking_api;

import com.dimantha.smart_parking_api.model.Vehicle;
import com.dimantha.smart_parking_api.repository.VehicleRepository;
import com.dimantha.smart_parking_api.service.VehicleService;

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
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleService vehicleService;

    @Test
    void testAddVehicle() {
        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleNumber("TEST 1234");
        vehicle.setOwnerName("TEST USER");
        vehicle.setVehicleType("CAR");

        when(vehicleRepository.save(vehicle)).thenReturn(vehicle);

        Vehicle result = vehicleService.addVehicle(vehicle);

        assertNotNull(result);
        assertEquals("TEST 1234", result.getVehicleNumber());
        verify(vehicleRepository).save(vehicle);
    }

    @Test
    void testGetAllVehicles() {
        List<Vehicle> vehicles = List.of(new Vehicle(), new Vehicle());

        when(vehicleRepository.findAll()).thenReturn(vehicles);

        List<Vehicle> result = vehicleService.getAllVehicles();

        assertEquals(2, result.size());
        verify(vehicleRepository).findAll();
    }

    @Test
    void testGetVehicleByNumber() {
        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleNumber("ABC 1234");

        when(vehicleRepository.findById("ABC 1234"))
                .thenReturn(Optional.of(vehicle));

        Optional<Vehicle> result =
                vehicleService.getVehicleByNumber("ABC 1234");

        assertTrue(result.isPresent());
        assertEquals("ABC 1234", result.get().getVehicleNumber());
    }

    @Test
    void testDeleteVehicle() {
        vehicleService.deleteVehicle("ABC 1234");

        verify(vehicleRepository).deleteById("ABC 1234");
    }

    @Test
    void testUpdateVehicle() {
        Vehicle existingVehicle = new Vehicle();
        existingVehicle.setVehicleNumber("ABC 1234");
        existingVehicle.setOwnerName("OLD OWNER");
        existingVehicle.setVehicleType("CAR");

        Vehicle updatedVehicle = new Vehicle();
        updatedVehicle.setOwnerName("NEW OWNER");
        updatedVehicle.setVehicleType("VAN");

        when(vehicleRepository.findById("ABC 1234"))
                .thenReturn(Optional.of(existingVehicle));

        when(vehicleRepository.save(existingVehicle))
                .thenReturn(existingVehicle);

        Optional<Vehicle> result =
                vehicleService.updateVehicle("ABC 1234", updatedVehicle);

        assertTrue(result.isPresent());
        assertEquals("NEW OWNER", result.get().getOwnerName());
        assertEquals("VAN", result.get().getVehicleType());
    }

    @Test
    void testUpdateVehicleNotFound() {
        Vehicle updatedVehicle = new Vehicle();

        when(vehicleRepository.findById("UNKNOWN"))
                .thenReturn(Optional.empty());

        Optional<Vehicle> result =
                vehicleService.updateVehicle("UNKNOWN", updatedVehicle);

        assertTrue(result.isEmpty());
        verify(vehicleRepository, never()).save(any());
    }
}