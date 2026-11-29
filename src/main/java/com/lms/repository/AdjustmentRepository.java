package com.lms.repository;

import com.lms.model.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AdjustmentRepository extends JpaRepository<Adjustment, Long> {
    List<Adjustment> findByLeave(LeaveRequest leave);
    Optional<Adjustment> findByLeaveAndSlotAndDate(LeaveRequest leave, TimetableSlot slot, LocalDate date);
    List<Adjustment> findBySubstitute(User substitute);
    List<Adjustment> findAllByOrderByDateDesc();
    List<Adjustment> findBySlot(TimetableSlot slot);
    long countBySubstituteAndStatus(User substitute, AdjustmentStatus status);
    boolean existsBySubstituteAndDateAndSlot_PeriodNoAndStatusIn(User substitute, LocalDate date, int periodNo,
                                                                  Collection<AdjustmentStatus> statuses);
}
