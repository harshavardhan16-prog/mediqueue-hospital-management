package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EmergencyWalkInRequest {
    @NotBlank
    private String patientName; // walk-in patient, may not be a registered user

    @NotNull
    private Integer durationMinutes; // how long the emergency consult takes - shifts subsequent slots
}
