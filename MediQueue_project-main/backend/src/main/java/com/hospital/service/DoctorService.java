package com.hospital.service;

import com.hospital.dto.DoctorResponse;
import com.hospital.dto.SlotRequest;
import com.hospital.dto.SlotResponse;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.NotFoundException;
import com.hospital.model.DoctorSlot;
import com.hospital.model.Role;
import com.hospital.model.User;
import com.hospital.repository.DoctorSlotRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final UserRepository userRepository;
    private final DoctorSlotRepository slotRepository;

    public List<DoctorResponse> listDoctors(String specialization) {
        List<User> doctors = (specialization == null || specialization.isBlank())
                ? userRepository.findByRole(Role.DOCTOR)
                : userRepository.findByRoleAndSpecializationContainingIgnoreCase(Role.DOCTOR, specialization);

        return doctors.stream().map(d -> DoctorResponse.builder()
                .id(d.getId())
                .name(d.getName())
                .specialization(d.getSpecialization())
                .email(d.getEmail())
                .phone(d.getPhone())
                .build()).toList();
    }

    public List<SlotResponse> getAvailableSlots(Long doctorId) {
        return slotRepository
                .findByDoctorIdAndBookedFalseAndStartTimeAfterOrderByStartTime(doctorId, LocalDateTime.now())
                .stream()
                .map(this::toSlotResponse)
                .toList();
    }

    /** Doctor defines their own weekly/daily availability. */
    public SlotResponse createSlot(User doctor, SlotRequest req) {
        if (req.getStartTime() == null || req.getEndTime() == null || !req.getEndTime().isAfter(req.getStartTime())) {
            throw new BadRequestException("endTime must be after startTime");
        }
        DoctorSlot slot = DoctorSlot.builder()
                .doctor(doctor)
                .startTime(req.getStartTime())
                .endTime(req.getEndTime())
                .booked(false)
                .build();
        slotRepository.save(slot);
        return toSlotResponse(slot);
    }

    public List<SlotResponse> getDoctorQueueForDay(Long doctorId, LocalDateTime dayStart, LocalDateTime dayEnd) {
        return slotRepository.findByDoctorIdAndStartTimeBetweenOrderByStartTime(doctorId, dayStart, dayEnd)
                .stream().map(this::toSlotResponse).toList();
    }

    User requireDoctor(Long doctorId) {
        User doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new NotFoundException("Doctor not found"));
        if (doctor.getRole() != Role.DOCTOR) {
            throw new BadRequestException("User is not a doctor");
        }
        return doctor;
    }

    private SlotResponse toSlotResponse(DoctorSlot s) {
        return SlotResponse.builder()
                .id(s.getId())
                .doctorId(s.getDoctor().getId())
                .doctorName(s.getDoctor().getName())
                .specialization(s.getDoctor().getSpecialization())
                .startTime(s.getStartTime())
                .endTime(s.getEndTime())
                .booked(s.isBooked())
                .build();
    }
}
