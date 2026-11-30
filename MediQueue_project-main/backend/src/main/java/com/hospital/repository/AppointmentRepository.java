package com.hospital.repository;

import com.hospital.model.Appointment;
import com.hospital.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<Appointment> findByDoctorIdAndStatusOrderBySlotStartTime(Long doctorId, AppointmentStatus status);
    Optional<Appointment> findByIdempotencyKey(String idempotencyKey);
    List<Appointment> findByDoctorIdOrderByCreatedAtDesc(Long doctorId);
    long countByStatus(AppointmentStatus status);
}
