package com.hospital.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BookAppointmentRequest {
    @NotNull
    private Long slotId;

    @NotNull
    private String idempotencyKey; // client-generated UUID, prevents duplicate bookings on retry
}
