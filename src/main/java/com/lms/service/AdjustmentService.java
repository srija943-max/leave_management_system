package com.lms.service;

import com.lms.model.*;
import com.lms.repository.AdjustmentRepository;
import com.lms.repository.TimetableSlotRepository;
import com.lms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

@Service
public class AdjustmentService {

    private final AdjustmentRepository adjustmentRepo;
    private final TimetableSlotRepository slotRepo;
    private final UserRepository userRepo;
    private final LeaveService leaveService;

    public AdjustmentService(AdjustmentRepository adjustmentRepo, TimetableSlotRepository slotRepo,
                             UserRepository userRepo, LeaveService leaveService) {
        this.adjustmentRepo = adjustmentRepo;
        this.slotRepo = slotRepo;
        this.userRepo = userRepo;
        this.leaveService = leaveService;
    }

    /** Every class the applicant has between fromDate and toDate, with arrangement status. */
    public List<AffectedClass> affectedClasses(LeaveRequest leave) {
        List<AffectedClass> result = new ArrayList<>();
        User faculty = leave.getApplicant();
        if (faculty.getRole() != Role.FACULTY) return result;

        for (LocalDate d = leave.getFromDate(); !d.isAfter(leave.getToDate()); d = d.plusDays(1)) {
            for (TimetableSlot slot : slotRepo.findByFacultyAndDayOfWeekOrderByPeriodNoAsc(faculty, d.getDayOfWeek())) {
                Adjustment adj = adjustmentRepo.findByLeaveAndSlotAndDate(leave, slot, d).orElse(null);
                result.add(new AffectedClass(d, slot, adj, freeFaculty(d, slot.getPeriodNo(), faculty)));
            }
        }
        return result;
    }

    /**
     * Faculty who can take a class on this date and period:
     * not the applicant, no own class in that period, not on leave that day,
     * and not already substituting somewhere else in that period.
     */
    public List<User> freeFaculty(LocalDate date, int period, User exclude) {
        List<User> free = new ArrayList<>();
        for (User f : userRepo.findByRoleOrderByNameAsc(Role.FACULTY)) {
            if (f.getId().equals(exclude.getId())) continue;
            if (slotRepo.existsByFacultyAndDayOfWeekAndPeriodNo(f, date.getDayOfWeek(), period)) continue;
            if (leaveService.isOnLeave(f, date)) continue;
            if (adjustmentRepo.existsBySubstituteAndDateAndSlot_PeriodNoAndStatusIn(f, date, period,
                    EnumSet.of(AdjustmentStatus.REQUESTED, AdjustmentStatus.ACCEPTED))) continue;
            free.add(f);
        }
        return free;
    }

    /** Applicant asks a colleague to take one class. Re-asking replaces a declined/pending request. */
    @Transactional
    public void requestSubstitute(Long leaveId, User applicant, Long slotId, LocalDate date, Long substituteId) {
        LeaveRequest leave = leaveService.getOwned(leaveId, applicant);
        if (leave.getStatus() != LeaveStatus.PENDING && leave.getStatus() != LeaveStatus.APPROVED) {
            throw new IllegalArgumentException("Adjustments can only be arranged for pending or approved leaves.");
        }
        TimetableSlot slot = slotRepo.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Class not found."));
        if (!slot.getFaculty().getId().equals(applicant.getId())) {
            throw new IllegalArgumentException("This class is not in your timetable.");
        }
        if (date == null || date.isBefore(leave.getFromDate()) || date.isAfter(leave.getToDate())
                || date.getDayOfWeek() != slot.getDayOfWeek()) {
            throw new IllegalArgumentException("The date does not match this class and leave.");
        }
        User substitute = userRepo.findById(substituteId)
                .orElseThrow(() -> new IllegalArgumentException("Choose a faculty member."));

        Adjustment adj = adjustmentRepo.findByLeaveAndSlotAndDate(leave, slot, date).orElse(null);
        if (adj != null && adj.getStatus() == AdjustmentStatus.ACCEPTED) {
            throw new IllegalArgumentException("This class is already accepted by " + adj.getSubstitute().getName() + ".");
        }
        boolean sameAsBefore = adj != null && adj.getSubstitute().getId().equals(substituteId);
        if (!sameAsBefore && freeFaculty(date, slot.getPeriodNo(), applicant).stream()
                .noneMatch(f -> f.getId().equals(substituteId))) {
            throw new IllegalArgumentException(substitute.getName() + " is not free in that period.");
        }
        if (adj == null) {
            adj = new Adjustment();
            adj.setLeave(leave);
            adj.setSlot(slot);
            adj.setDate(date);
        }
        adj.setSubstitute(substitute);
        adj.setStatus(AdjustmentStatus.REQUESTED);
        adj.setNote(null);
        adjustmentRepo.save(adj);
    }

    /** The substitute accepts or declines. */
    @Transactional
    public void respond(Long adjustmentId, User substitute, boolean accept, String note) {
        Adjustment adj = adjustmentRepo.findById(adjustmentId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found."));
        if (!adj.getSubstitute().getId().equals(substitute.getId())) {
            throw new IllegalArgumentException("This request was not sent to you.");
        }
        if (adj.getStatus() != AdjustmentStatus.REQUESTED) {
            throw new IllegalArgumentException("You have already answered this request.");
        }
        adj.setStatus(accept ? AdjustmentStatus.ACCEPTED : AdjustmentStatus.DECLINED);
        adj.setNote(note == null || note.isBlank() ? null : note.trim());
        adjustmentRepo.save(adj);
    }

    public List<Adjustment> forSubstitute(User u) {
        List<Adjustment> list = new ArrayList<>(adjustmentRepo.findBySubstitute(u));
        list.sort(Comparator.comparing(Adjustment::getDate)
                .thenComparingInt(a -> a.getSlot().getPeriodNo()));
        return list;
    }

    public long pendingFor(User u) {
        return adjustmentRepo.countBySubstituteAndStatus(u, AdjustmentStatus.REQUESTED);
    }

    public List<Adjustment> all() { return adjustmentRepo.findAllByOrderByDateDesc(); }

    /** "accepted / total" counts for the admin, e.g. [3, 5]. */
    public long[] progress(LeaveRequest leave) {
        List<AffectedClass> classes = affectedClasses(leave);
        long accepted = classes.stream()
                .filter(c -> c.getAdjustment() != null && c.getAdjustment().getStatus() == AdjustmentStatus.ACCEPTED)
                .count();
        return new long[]{accepted, classes.size()};
    }
}
