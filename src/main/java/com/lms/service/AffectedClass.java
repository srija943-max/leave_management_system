package com.lms.service;

import com.lms.model.Adjustment;
import com.lms.model.TimetableSlot;
import com.lms.model.User;

import java.time.LocalDate;
import java.util.List;

/** One class the faculty member will miss during a leave, with who can take it. */
public class AffectedClass {
    private final LocalDate date;
    private final TimetableSlot slot;
    private final Adjustment adjustment;          // null if not arranged yet
    private final List<User> availableFaculty;    // free in that period on that date

    public AffectedClass(LocalDate date, TimetableSlot slot, Adjustment adjustment, List<User> availableFaculty) {
        this.date = date;
        this.slot = slot;
        this.adjustment = adjustment;
        this.availableFaculty = availableFaculty;
    }

    public LocalDate getDate() { return date; }
    public TimetableSlot getSlot() { return slot; }
    public Adjustment getAdjustment() { return adjustment; }
    public List<User> getAvailableFaculty() { return availableFaculty; }
}
