package com.hospital.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SlotRequest {
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
