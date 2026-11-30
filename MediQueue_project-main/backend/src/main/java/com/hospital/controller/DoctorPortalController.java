package com.hospital.controller;

import com.hospital.dto.*;
import com.hospital.model.User;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Authenticated doctor-only endpoints - manage own schedule and queue. */
@RestController
@RequestMapping("/api/doctor")
@RequiredArgsConstructor
public class DoctorPortalController {

    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    @PostMapping("/slots")
    public ResponseEntity<SlotResponse> createSlot(@AuthenticationPrincipal User doctor,
                                                     @RequestBody SlotRequest req) {
        return ResponseEntity.ok(doctorService.createSlot(doctor, req));
    }

    @GetMapping("/queue")
    public ResponseEntity<List<SlotResponse>> todaysQueue(@AuthenticationPrincipal User doctor) {
        LocalDate today = LocalDate.now();
        return ResponseEntity.ok(doctorService.getDoctorQueueForDay(
                doctor.getId(), today.atStartOfDay(), today.atTime(23, 59, 59)));
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentResponse>> myAppointments(@AuthenticationPrincipal User doctor) {
        return ResponseEntity.ok(appointmentService.getDoctorAppointments(doctor.getId()));
    }

    @PatchMapping("/appointments/{id}/complete")
    public ResponseEntity<AppointmentResponse> complete(@AuthenticationPrincipal User doctor,
                                                          @PathVariable Long id,
                                                          @RequestBody(required = false) UpdateNotesRequest req) {
        String notes = req != null ? req.getNotes() : null;
        return ResponseEntity.ok(appointmentService.markCompleted(doctor, id, notes));
    }

    @PatchMapping("/appointments/{id}/no-show")
    public ResponseEntity<AppointmentResponse> noShow(@AuthenticationPrincipal User doctor,
                                                        @PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.markNoShow(doctor, id));
    }

    @PostMapping("/emergency-walk-in")
    public ResponseEntity<AppointmentResponse> emergencyWalkIn(@AuthenticationPrincipal User doctor,
                                                                 @Valid @RequestBody EmergencyWalkInRequest req) {
        return ResponseEntity.ok(appointmentService.insertEmergencyWalkIn(doctor, req));
    }
}
