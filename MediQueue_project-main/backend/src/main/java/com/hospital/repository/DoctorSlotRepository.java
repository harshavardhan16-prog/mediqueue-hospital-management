package com.hospital.repository;

import com.hospital.model.DoctorSlot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DoctorSlotRepository extends JpaRepository<DoctorSlot, Long> {

    List<DoctorSlot> findByDoctorIdAndBookedFalseAndStartTimeAfterOrderByStartTime(
            Long doctorId, LocalDateTime after);

    List<DoctorSlot> findByDoctorIdAndStartTimeBetweenOrderByStartTime(
            Long doctorId, LocalDateTime from, LocalDateTime to);

    // Pessimistic lock variant - alternative strategy to @Version optimistic locking,
    // useful under very high contention on a single slot.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from DoctorSlot s where s.id = :id")
    Optional<DoctorSlot> findByIdForUpdate(Long id);
}
