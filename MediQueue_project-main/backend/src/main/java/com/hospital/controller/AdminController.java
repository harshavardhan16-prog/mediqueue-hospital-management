package com.hospital.controller;

import com.hospital.dto.AnalyticsResponse;
import com.hospital.dto.DoctorResponse;
import com.hospital.service.AdminService;
import com.hospital.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Admin-only endpoints - hospital-wide visibility and management. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final DoctorService doctorService;

    @GetMapping("/analytics")
    public ResponseEntity<AnalyticsResponse> analytics() {
        return ResponseEntity.ok(adminService.getAnalytics());
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<DoctorResponse>> allDoctors() {
        return ResponseEntity.ok(doctorService.listDoctors(null));
    }
}
