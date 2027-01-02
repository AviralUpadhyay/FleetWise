package com.fleetwise.fleet_management.service;
import java.util.List;
import com.fleetwise.fleet_management.exception.ResourceNotFoundException;
import com.fleetwise.fleet_management.dto.VehicleRequest;
import com.fleetwise.fleet_management.dto.VehicleResponse;
import com.fleetwise.fleet_management.entity.Vehicle;
import com.fleetwise.fleet_management.enums.VehicleStatus;
import com.fleetwise.fleet_management.exception.DuplicateResourceException;
import com.fleetwise.fleet_management.repository.VehicleRepository;
import com.fleetwise.fleet_management.dto.VehicleStatusRequest;
import com.fleetwise.fleet_management.exception.InvalidStateException;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final EntityManager entityManager;

    public VehicleService(
            VehicleRepository vehicleRepository,
            EntityManager entityManager) {

        this.vehicleRepository = vehicleRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public VehicleResponse addVehicle(VehicleRequest request) {

        // Step 1: Normalize registration number
        String registrationNumber = request.getRegistrationNumber()
                .trim()
                .toUpperCase(Locale.ROOT);

        // Step 2: Check duplicate registration
        if (vehicleRepository.existsByRegistrationNumber(
                registrationNumber)) {

            throw new DuplicateResourceException(
                    "Vehicle already registered: " + registrationNumber
            );
        }

        // Step 3: Convert Request DTO into Entity
        Vehicle vehicle = new Vehicle();

        vehicle.setRegistrationNumber(registrationNumber);
        vehicle.setModel(request.getModel());
        vehicle.setManufacturer(request.getManufacturer());
        vehicle.setVehicleType(request.getVehicleType());
        vehicle.setCapacity(request.getCapacity());
        vehicle.setFuelType(request.getFuelType());

        // Step 4: Assign initial status
        vehicle.setStatus(VehicleStatus.AVAILABLE);

        // Step 5: Save vehicle into database
        Vehicle savedVehicle = vehicleRepository.saveAndFlush(vehicle);

        // Step 6: Retrieve database-generated timestamps
        entityManager.refresh(savedVehicle);

        // Step 7: Convert Entity into Response DTO
        return mapToResponse(savedVehicle);
    }

    private VehicleResponse mapToResponse(Vehicle vehicle) {

        VehicleResponse response = new VehicleResponse();

        response.setId(vehicle.getId());
        response.setRegistrationNumber(vehicle.getRegistrationNumber());
        response.setModel(vehicle.getModel());
        response.setManufacturer(vehicle.getManufacturer());
        response.setVehicleType(vehicle.getVehicleType());
        response.setCapacity(vehicle.getCapacity());
        response.setFuelType(vehicle.getFuelType());
        response.setStatus(vehicle.getStatus());
        response.setCreatedAt(vehicle.getCreatedAt());
        response.setUpdatedAt(vehicle.getUpdatedAt());

        return response;
    }
    @Transactional(readOnly = true)
    public List<VehicleResponse> getAllVehicles() {

        return vehicleRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(Long id) {

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found with ID: " + id
                ));

        return mapToResponse(vehicle);
    }
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleByRegistrationNumber(
            String registrationNumber) {

        String normalizedNumber = registrationNumber
                .trim()
                .toUpperCase(Locale.ROOT);

        Vehicle vehicle = vehicleRepository
                .findByRegistrationNumber(normalizedNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found with registration number: "
                                + normalizedNumber
                ));

        return mapToResponse(vehicle);
    }
    @Transactional(readOnly = true)
    public List<VehicleResponse> getVehiclesByStatus(
            VehicleStatus status) {

        return vehicleRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Transactional
    public VehicleResponse updateVehicle(
            Long id, VehicleRequest request) {

        // Step 1: Find existing vehicle
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found with ID: " + id
                ));

        // Step 2: Normalize registration number
        String registrationNumber = request.getRegistrationNumber()
                .trim()
                .toUpperCase(Locale.ROOT);

        // Step 3: Check duplicate registration
        if (!vehicle.getRegistrationNumber().equals(registrationNumber)
                && vehicleRepository.existsByRegistrationNumber(
                registrationNumber)) {

            throw new DuplicateResourceException(
                    "Vehicle already registered: " + registrationNumber
            );
        }

        // Step 4: Update editable fields
        vehicle.setRegistrationNumber(registrationNumber);
        vehicle.setModel(request.getModel());
        vehicle.setManufacturer(request.getManufacturer());
        vehicle.setVehicleType(request.getVehicleType());
        vehicle.setCapacity(request.getCapacity());
        vehicle.setFuelType(request.getFuelType());

        // Step 5: Synchronize changes with database
        entityManager.flush();

        // Step 6: Retrieve database-generated values
        entityManager.refresh(vehicle);

        // Step 7: Return response
        return mapToResponse(vehicle);
    }
    @Transactional
    public VehicleResponse updateVehicleStatus(
            Long id, VehicleStatusRequest request) {

        // Step 1: Find vehicle
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found with ID: " + id
                ));

        // Step 2: Get current and requested status
        VehicleStatus currentStatus = vehicle.getStatus();
        VehicleStatus newStatus = request.getStatus();

        // Step 3: No change required
        if (currentStatus == newStatus) {
            return mapToResponse(vehicle);
        }

        // Step 4: Validate state transition
        validateStatusTransition(currentStatus, newStatus);

        // Step 5: Update status
        vehicle.setStatus(newStatus);

        // Step 6: Synchronize with database
        entityManager.flush();
        entityManager.refresh(vehicle);

        // Step 7: Return response
        return mapToResponse(vehicle);
    }
    private void validateStatusTransition(
            VehicleStatus currentStatus,
            VehicleStatus newStatus) {

        boolean allowed = switch (currentStatus) {

            case AVAILABLE ->
                    newStatus == VehicleStatus.IN_MAINTENANCE
                            || newStatus == VehicleStatus.OUT_OF_SERVICE;

            case IN_MAINTENANCE, OUT_OF_SERVICE ->
                    newStatus == VehicleStatus.AVAILABLE;

            case ASSIGNED -> false;
        };

        if (!allowed) {
            throw new InvalidStateException(
                    "Cannot change vehicle status from "
                            + currentStatus + " to " + newStatus
            );
        }
    }
    @Transactional
    public void deleteVehicle(Long id) {

        // Step 1: Find vehicle
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found with ID: " + id
                ));

        // Step 2: Validate vehicle status
        if (vehicle.getStatus() != VehicleStatus.OUT_OF_SERVICE) {

            throw new InvalidStateException(
                    "Only OUT_OF_SERVICE vehicles can be deleted"
            );
        }

        // Step 3: Check associated trip records
        if (vehicleRepository.countAssociatedTrips(id) > 0) {

            throw new InvalidStateException(
                    "Cannot delete vehicle with existing trip records"
            );
        }

        // Step 4: Check associated maintenance records
        if (vehicleRepository
                .countAssociatedMaintenanceRecords(id) > 0) {

            throw new InvalidStateException(
                    "Cannot delete vehicle with maintenance records"
            );
        }

        // Step 5: Delete vehicle
        vehicleRepository.delete(vehicle);

        // Step 6: Synchronize deletion with database
        vehicleRepository.flush();
    }
}