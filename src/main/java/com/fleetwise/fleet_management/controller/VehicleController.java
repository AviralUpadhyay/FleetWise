package com.fleetwise.fleet_management.controller;

import com.fleetwise.fleet_management.dto.VehicleRequest;
import com.fleetwise.fleet_management.dto.VehicleResponse;
import com.fleetwise.fleet_management.dto.VehicleStatusRequest;
import com.fleetwise.fleet_management.enums.VehicleStatus;
import com.fleetwise.fleet_management.service.VehicleService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    // 1. Register a new vehicle
    @PostMapping
    public ResponseEntity<VehicleResponse> addVehicle(
            @Valid @RequestBody VehicleRequest request) {

        VehicleResponse response =
                vehicleService.addVehicle(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Get all vehicles or filter by status
    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getVehicles(
            @RequestParam(required = false) VehicleStatus status) {

        List<VehicleResponse> vehicles;

        if (status == null) {
            vehicles = vehicleService.getAllVehicles();
        } else {
            vehicles = vehicleService.getVehiclesByStatus(status);
        }

        return ResponseEntity.ok(vehicles);
    }

    // 3. Get vehicle by ID
    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getVehicleById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                vehicleService.getVehicleById(id)
        );
    }

    // 4. Search by registration number
    @GetMapping("/search")
    public ResponseEntity<VehicleResponse> getVehicleByRegistrationNumber(
            @RequestParam String registrationNumber) {

        return ResponseEntity.ok(
                vehicleService.getVehicleByRegistrationNumber(
                        registrationNumber
                )
        );
    }

    // 5. Update vehicle details
    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponse> updateVehicle(
            @PathVariable Long id,
            @Valid @RequestBody VehicleRequest request) {

        return ResponseEntity.ok(
                vehicleService.updateVehicle(id, request)
        );
    }

    // 6. Update vehicle status
    @PatchMapping("/{id}/status")
    public ResponseEntity<VehicleResponse> updateVehicleStatus(
            @PathVariable Long id,
            @Valid @RequestBody VehicleStatusRequest request) {

        return ResponseEntity.ok(
                vehicleService.updateVehicleStatus(id, request)
        );
    }

    // 7. Delete vehicle
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(
            @PathVariable Long id) {

        vehicleService.deleteVehicle(id);

        return ResponseEntity.noContent().build();
    }
}