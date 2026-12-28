package com.dimantha.smart_parking_api.repository;

import com.dimantha.smart_parking_api.model.ParkingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.Query;

@Repository
public interface ParkingRecordRepository extends JpaRepository<ParkingRecord, Integer> {

    Optional<ParkingRecord> findByVehicleNumberAndExitTimeIsNull(String vehicleNumber);
    List<ParkingRecord> findByVehicleNumber(String vehicleNumber);

    long countByExitTimeIsNull();
    long countByExitTimeIsNotNull();

    @Query("SELECT COALESCE(SUM(p.paymentAmount), 0) FROM ParkingRecord p")
    BigDecimal getTotalRevenue();
}