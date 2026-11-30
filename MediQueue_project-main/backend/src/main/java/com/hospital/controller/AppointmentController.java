package com.hospital.controller;

import com.hospital.dto.AppointmentResponse;
import com.hospital.dto.BookAppointmentRequest;
import com.hospital.model.User;
import com.hospital.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Authenticated patient endpoints - book/cancel/view own appointments. */
@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping("/book")
    public ResponseEntity<AppointmentResponse> book(@AuthenticationPrincipal User patient,
                                                      @Valid @RequestBody BookAppointmentRequest req) {
        return ResponseEntity.ok(appointmentService.book(patient, req));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<AppointmentResponse> cancel(@AuthenticationPrincipal User patient,
                                                        @PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.cancel(patient, id));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<AppointmentResponse>> myAppointments(@AuthenticationPrincipal User patient) {
        return ResponseEntity.ok(appointmentService.getPatientAppointments(patient.getId()));
    }
}
