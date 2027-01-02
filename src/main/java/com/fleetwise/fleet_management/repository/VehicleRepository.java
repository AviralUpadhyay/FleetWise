package com.fleetwise.fleet_management.repository;

import com.fleetwise.fleet_management.entity.Vehicle;
import com.fleetwise.fleet_management.enums.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByRegistrationNumber(String registrationNumber);

    boolean existsByRegistrationNumber(String registrationNumber);

    List<Vehicle> findByStatus(VehicleStatus status);
    @Query(
            value = """
        SELECT COUNT(*)
        FROM trips
        WHERE vehicle_id = :vehicleId
        """,
            nativeQuery = true
    )
    long countAssociatedTrips(
            @Param("vehicleId") Long vehicleId);


    @Query(
            value = """
        SELECT COUNT(*)
        FROM maintenance_records
        WHERE vehicle_id = :vehicleId
        """,
            nativeQuery = true
    )
    long countAssociatedMaintenanceRecords(
            @Param("vehicleId") Long vehicleId);
}