package com.dimantha.smart_parking_api.repository;

import com.dimantha.smart_parking_api.model.ParkingSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, String> {
    boolean existsByVehicleNumber(String vehicleNumber);
}