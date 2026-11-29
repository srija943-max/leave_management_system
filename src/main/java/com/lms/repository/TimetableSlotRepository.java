package com.lms.repository;

import com.lms.model.TimetableSlot;
import com.lms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;

public interface TimetableSlotRepository extends JpaRepository<TimetableSlot, Long> {
    List<TimetableSlot> findByFaculty(User faculty);
    List<TimetableSlot> findByFacultyAndDayOfWeekOrderByPeriodNoAsc(User faculty, DayOfWeek day);
    boolean existsByFacultyAndDayOfWeekAndPeriodNo(User faculty, DayOfWeek day, int periodNo);
    boolean existsByClassNameIgnoreCaseAndDayOfWeekAndPeriodNo(String className, DayOfWeek day, int periodNo);
}
