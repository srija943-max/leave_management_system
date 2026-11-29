package com.lms.service;

import com.lms.model.*;
import com.lms.repository.AdjustmentRepository;
import com.lms.repository.LeaveRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

@Service
public class LeaveService {

    private final LeaveRequestRepository leaveRepo;
    private final AdjustmentRepository adjustmentRepo;

    public LeaveService(LeaveRequestRepository leaveRepo, AdjustmentRepository adjustmentRepo) {
        this.leaveRepo = leaveRepo;
        this.adjustmentRepo = adjustmentRepo;
    }

    public LeaveRequest apply(User applicant, LeaveType type, LocalDate from, LocalDate to, String reason) {
        if (type == null || from == null || to == null) {
            throw new IllegalArgumentException("Leave type, from date and to date are required.");
        }
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("The 'to' date cannot be before the 'from' date.");
        }
        if (from.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Leave cannot start in the past.");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Please give a reason for the leave.");
        }
        if (leaveRepo.existsOverlap(applicant, from, to, EnumSet.of(LeaveStatus.PENDING, LeaveStatus.APPROVED))) {
            throw new IllegalArgumentException("You already have a pending or approved leave on some of these dates.");
        }
        LeaveRequest l = new LeaveRequest();
        l.setApplicant(applicant);
        l.setLeaveType(type);
        l.setFromDate(from);
        l.setToDate(to);
        l.setReason(reason.trim());
        return leaveRepo.save(l);
    }

    public List<LeaveRequest> myLeaves(User user) {
        return leaveRepo.findByApplicantOrderByAppliedOnDesc(user);
    }

    public List<LeaveRequest> all(LeaveStatus status, Role role) {
        return leaveRepo.findAllByOrderByAppliedOnDesc().stream()
                .filter(l -> status == null || l.getStatus() == status)
                .filter(l -> role == null || l.getApplicant().getRole() == role)
                .toList();
    }

    public LeaveRequest get(Long id) {
        return leaveRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Leave request not found."));
    }

    /** A leave the given user owns; throws otherwise so users cannot touch others' leaves. */
    public LeaveRequest getOwned(Long id, User owner) {
        LeaveRequest l = get(id);
        if (!l.getApplicant().getId().equals(owner.getId())) {
            throw new IllegalArgumentException("This leave request does not belong to you.");
        }
        return l;
    }

    @Transactional
    public void cancel(Long id, User owner) {
        LeaveRequest l = getOwned(id, owner);
        if (l.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalArgumentException("Only pending requests can be cancelled.");
        }
        l.setStatus(LeaveStatus.CANCELLED);
        leaveRepo.save(l);
        adjustmentRepo.deleteAll(adjustmentRepo.findByLeave(l));   // free the substitutes
    }

    @Transactional
    public void decide(Long id, boolean approve, String remark) {
        LeaveRequest l = get(id);
        if (l.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalArgumentException("This request has already been " + l.getStatus().name().toLowerCase() + ".");
        }
        l.setStatus(approve ? LeaveStatus.APPROVED : LeaveStatus.REJECTED);
        l.setAdminRemark(remark == null || remark.isBlank() ? null : remark.trim());
        l.setDecidedOn(LocalDateTime.now());
        leaveRepo.save(l);
        if (!approve) {
            adjustmentRepo.deleteAll(adjustmentRepo.findByLeave(l));
        }
    }

    public long count(LeaveStatus status) { return leaveRepo.countByStatus(status); }

    public long count(User user, LeaveStatus status) { return leaveRepo.countByApplicantAndStatus(user, status); }

    public boolean isOnLeave(User user, LocalDate date) {
        return leaveRepo.existsOverlap(user, date, date, EnumSet.of(LeaveStatus.PENDING, LeaveStatus.APPROVED));
    }
}
