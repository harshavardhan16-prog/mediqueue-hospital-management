package com.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AnalyticsResponse {
    private long totalAppointments;
    private long bookedCount;
    private long completedCount;
    private long cancelledCount;
    private long noShowCount;
    private long totalDoctors;
    private long totalPatients;
}
