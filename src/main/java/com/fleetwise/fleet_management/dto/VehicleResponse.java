package com.fleetwise.fleet_management.dto;

import com.fleetwise.fleet_management.enums.VehicleStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class VehicleResponse {

    private Long id;

    private String registrationNumber;

    private String model;

    private String manufacturer;

    private String vehicleType;

    private BigDecimal capacity;

    private String fuelType;

    private VehicleStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}