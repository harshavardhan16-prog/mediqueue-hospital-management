package com.hospital.controller;

import com.hospital.dto.DoctorResponse;
import com.hospital.dto.SlotResponse;
import com.hospital.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Public endpoints - patients browse doctors and availability without needing to log in. */
@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping
    public ResponseEntity<List<DoctorResponse>> listDoctors(
            @RequestParam(required = false) String specialization) {
        return ResponseEntity.ok(doctorService.listDoctors(specialization));
    }

    @GetMapping("/{doctorId}/slots")
    public ResponseEntity<List<SlotResponse>> availableSlots(@PathVariable Long doctorId) {
        return ResponseEntity.ok(doctorService.getAvailableSlots(doctorId));
    }
}
