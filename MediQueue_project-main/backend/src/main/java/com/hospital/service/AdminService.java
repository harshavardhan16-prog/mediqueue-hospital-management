package com.hospital.service;

import com.hospital.dto.AnalyticsResponse;
import com.hospital.model.AppointmentStatus;
import com.hospital.model.Role;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public AnalyticsResponse getAnalytics() {
        return AnalyticsResponse.builder()
                .totalAppointments(appointmentRepository.count())
                .bookedCount(appointmentRepository.countByStatus(AppointmentStatus.BOOKED))
                .completedCount(appointmentRepository.countByStatus(AppointmentStatus.COMPLETED))
                .cancelledCount(appointmentRepository.countByStatus(AppointmentStatus.CANCELLED))
                .noShowCount(appointmentRepository.countByStatus(AppointmentStatus.NO_SHOW))
                .totalDoctors(userRepository.findByRole(Role.DOCTOR).size())
                .totalPatients(userRepository.findByRole(Role.PATIENT).size())
                .build();
    }
}
