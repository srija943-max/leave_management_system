package com.lms.service;

import com.lms.model.TimetableSlot;
import com.lms.model.User;
import com.lms.repository.AdjustmentRepository;
import com.lms.repository.TimetableSlotRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.*;

@Service
public class TimetableService {

    /** College working days and periods per day. Change here if your college differs. */
    public static final List<DayOfWeek> DAYS = List.of(
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);
    public static final int PERIODS = 7;

    private final TimetableSlotRepository slotRepo;
    private final AdjustmentRepository adjustmentRepo;

    public TimetableService(TimetableSlotRepository slotRepo, AdjustmentRepository adjustmentRepo) {
        this.slotRepo = slotRepo;
        this.adjustmentRepo = adjustmentRepo;
    }

    /** Map with key "MONDAY-3" so the page can draw a day x period grid. */
    public Map<String, TimetableSlot> grid(User faculty) {
        Map<String, TimetableSlot> grid = new HashMap<>();
        for (TimetableSlot s : slotRepo.findByFaculty(faculty)) {
            grid.put(s.getDayOfWeek().name() + "-" + s.getPeriodNo(), s);
        }
        return grid;
    }

    public int count(User faculty) { return slotRepo.findByFaculty(faculty).size(); }

    public TimetableSlot add(User faculty, DayOfWeek day, int period, String subject, String className, String room) {
        if (day == null || period < 1 || period > PERIODS) {
            throw new IllegalArgumentException("Choose a valid day and a period between 1 and " + PERIODS + ".");
        }
        if (subject == null || subject.isBlank() || className == null || className.isBlank()) {
            throw new IllegalArgumentException("Subject and class are required.");
        }
        if (slotRepo.existsByFacultyAndDayOfWeekAndPeriodNo(faculty, day, period)) {
            throw new IllegalArgumentException(faculty.getName() + " already has a class on " + day + " period " + period + ".");
        }
        if (slotRepo.existsByClassNameIgnoreCaseAndDayOfWeekAndPeriodNo(className.trim(), day, period)) {
            throw new IllegalArgumentException("Class " + className.trim() + " already has another subject on " + day + " period " + period + ".");
        }
        return slotRepo.save(new TimetableSlot(faculty, day, period, subject.trim(), className.trim(),
                room == null || room.isBlank() ? null : room.trim()));
    }

    public void delete(Long slotId) {
        TimetableSlot s = slotRepo.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Timetable slot not found."));
        if (!adjustmentRepo.findBySlot(s).isEmpty()) {
            throw new IllegalArgumentException("This class has adjustment records, so it cannot be deleted.");
        }
        slotRepo.delete(s);
    }
}
