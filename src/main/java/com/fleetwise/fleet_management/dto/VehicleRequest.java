package com.fleetwise.fleet_management.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class VehicleRequest {

    @NotBlank(message = "Registration number is required")
    @Size(max = 20)
    private String registrationNumber;

    @NotBlank(message = "Model is required")
    @Size(max = 100)
    private String model;

    @Size(max = 100)
    private String manufacturer;

    @NotBlank(message = "Vehicle type is required")
    @Size(max = 50)
    private String vehicleType;

    @NotNull(message = "Capacity is required")
    @Positive(message = "Capacity must be greater than zero")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal capacity;

    @NotBlank(message = "Fuel type is required")
    @Size(max = 30)
    private String fuelType;
}