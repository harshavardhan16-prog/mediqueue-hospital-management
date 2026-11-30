package com.hospital.service;

import com.hospital.dto.AppointmentResponse;
import com.hospital.dto.BookAppointmentRequest;
import com.hospital.dto.EmergencyWalkInRequest;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ConflictException;
import com.hospital.exception.NotFoundException;
import com.hospital.model.*;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorSlotRepository slotRepository;

    /**
     * Books an appointment for a given slot.
     *
     * CONCURRENCY: relies on DoctorSlot.version (@Version / optimistic locking).
     * If two requests race to book the same slot, the second save() here will
     * throw OptimisticLockingFailureException because the row's version column
     * changed underneath it - Spring translates that into a 409 Conflict via
     * GlobalExceptionHandler, so only one of the two requests ever wins.
     *
     * IDEMPOTENCY: if the client retries the same request (e.g. due to a
     * network timeout) with the same idempotencyKey, we return the existing
     * appointment instead of creating a duplicate booking.
     */
    @Transactional
    public AppointmentResponse book(User patient, BookAppointmentRequest req) {
        var existing = appointmentRepository.findByIdempotencyKey(req.getIdempotencyKey());
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        DoctorSlot slot = slotRepository.findById(req.getSlotId())
                .orElseThrow(() -> new NotFoundException("Slot not found"));

        if (slot.isBooked()) {
            throw new ConflictException("This slot has already been booked");
        }

        slot.setBooked(true);

        try {
            slotRepository.saveAndFlush(slot); // version check happens here
        } catch (OptimisticLockingFailureException ex) {
            throw new ConflictException("This slot was just booked by someone else. Please choose another slot.");
        }

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(slot.getDoctor())
                .slot(slot)
                .status(AppointmentStatus.BOOKED)
                .emergencyWalkIn(false)
                .idempotencyKey(req.getIdempotencyKey())
                .createdAt(LocalDateTime.now())
                .build();

        appointmentRepository.save(appointment);
        return toResponse(appointment);
    }

    @Transactional
    public AppointmentResponse cancel(User requester, Long appointmentId) {
        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NotFoundException("Appointment not found"));

        boolean isOwner = appt.getPatient().getId().equals(requester.getId());
        boolean isAdmin = requester.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new BadRequestException("You cannot cancel someone else's appointment");
        }

        appt.setStatus(AppointmentStatus.CANCELLED);
        DoctorSlot slot = appt.getSlot();
        slot.setBooked(false);
        slotRepository.save(slot);
        appointmentRepository.save(appt);
        return toResponse(appt);
    }

    @Transactional
    public AppointmentResponse markCompleted(User doctor, Long appointmentId, String notes) {
        Appointment appt = requireOwnedByDoctor(doctor, appointmentId);
        appt.setStatus(AppointmentStatus.COMPLETED);
        if (notes != null) appt.setNotes(notes);
        appointmentRepository.save(appt);
        return toResponse(appt);
    }

    @Transactional
    public AppointmentResponse markNoShow(User doctor, Long appointmentId) {
        Appointment appt = requireOwnedByDoctor(doctor, appointmentId);
        appt.setStatus(AppointmentStatus.NO_SHOW);
        appointmentRepository.save(appt);
        return toResponse(appt);
    }

    /**
     * DYNAMIC SLOT RECALCULATION: inserts an emergency walk-in for a doctor
     * right now, then shifts every subsequent BOOKED slot for that doctor
     * later that day by the emergency's duration - keeping the whole queue
     * consistent instead of causing a pile-up of missed appointments.
     */
    @Transactional
    public AppointmentResponse insertEmergencyWalkIn(User doctor, EmergencyWalkInRequest req) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = now.plusMinutes(req.getDurationMinutes());

        DoctorSlot emergencySlot = DoctorSlot.builder()
                .doctor(doctor)
                .startTime(now)
                .endTime(end)
                .booked(true)
                .build();
        slotRepository.save(emergencySlot);

        // Shift every later slot (booked or not) for this doctor, same day, forward
        LocalDateTime dayEnd = now.toLocalDate().atTime(23, 59, 59);
        List<DoctorSlot> laterSlots = slotRepository
                .findByDoctorIdAndStartTimeBetweenOrderByStartTime(doctor.getId(), now, dayEnd);

        long shiftMinutes = req.getDurationMinutes();
        for (DoctorSlot s : laterSlots) {
            s.setStartTime(s.getStartTime().plusMinutes(shiftMinutes));
            s.setEndTime(s.getEndTime().plusMinutes(shiftMinutes));
            slotRepository.save(s);
        }

        // Placeholder "patient" record isn't created for walk-ins without accounts;
        // we store the appointment against the doctor with a note instead.
        Appointment appt = Appointment.builder()
                .patient(doctor) // no registered patient - see notes field for actual name
                .doctor(doctor)
                .slot(emergencySlot)
                .status(AppointmentStatus.BOOKED)
                .emergencyWalkIn(true)
                .notes("Walk-in: " + req.getPatientName())
                .idempotencyKey("emergency-" + emergencySlot.getId())
                .createdAt(now)
                .build();
        appointmentRepository.save(appt);

        return toResponse(appt);
    }

    public List<AppointmentResponse> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientIdOrderByCreatedAtDesc(patientId)
                .stream().map(this::toResponse).toList();
    }

    public List<AppointmentResponse> getDoctorAppointments(Long doctorId) {
        return appointmentRepository.findByDoctorIdOrderByCreatedAtDesc(doctorId)
                .stream().map(this::toResponse).toList();
    }

    private Appointment requireOwnedByDoctor(User doctor, Long appointmentId) {
        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NotFoundException("Appointment not found"));
        if (!appt.getDoctor().getId().equals(doctor.getId())) {
            throw new BadRequestException("This appointment does not belong to you");
        }
        return appt;
    }

    private AppointmentResponse toResponse(Appointment a) {
        return AppointmentResponse.builder()
                .id(a.getId())
                .patientName(a.isEmergencyWalkIn() ? a.getNotes() : a.getPatient().getName())
                .doctorName(a.getDoctor().getName())
                .specialization(a.getDoctor().getSpecialization())
                .startTime(a.getSlot().getStartTime())
                .endTime(a.getSlot().getEndTime())
                .status(a.getStatus())
                .notes(a.getNotes())
                .emergencyWalkIn(a.isEmergencyWalkIn())
                .build();
    }
}
