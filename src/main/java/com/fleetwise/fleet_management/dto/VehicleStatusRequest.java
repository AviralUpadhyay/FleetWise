package com.fleetwise.fleet_management.dto;

import com.fleetwise.fleet_management.enums.VehicleStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VehicleStatusRequest {

    @NotNull(message = "Vehicle status is required")
    private VehicleStatus status;
}