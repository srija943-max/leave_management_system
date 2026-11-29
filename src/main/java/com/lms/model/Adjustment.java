package com.lms.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * A class adjustment: while a faculty member is on leave, one of their classes
 * (slot) on a specific date is handed to a substitute faculty member.
 */
@Entity
@Table(name = "adjustments")
public class Adjustment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "leave_id")
    private LeaveRequest leave;

    @ManyToOne(optional = false)
    @JoinColumn(name = "slot_id")
    private TimetableSlot slot;

    @Column(name = "class_date", nullable = false)
    private LocalDate date;

    @ManyToOne(optional = false)
    @JoinColumn(name = "substitute_id")
    private User substitute;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AdjustmentStatus status = AdjustmentStatus.REQUESTED;

    @Column(length = 300)
    private String note;

    @Column(name = "created_on", nullable = false)
    private LocalDateTime createdOn = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LeaveRequest getLeave() { return leave; }
    public void setLeave(LeaveRequest leave) { this.leave = leave; }
    public TimetableSlot getSlot() { return slot; }
    public void setSlot(TimetableSlot slot) { this.slot = slot; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public User getSubstitute() { return substitute; }
    public void setSubstitute(User substitute) { this.substitute = substitute; }
    public AdjustmentStatus getStatus() { return status; }
    public void setStatus(AdjustmentStatus status) { this.status = status; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public LocalDateTime getCreatedOn() { return createdOn; }
    public void setCreatedOn(LocalDateTime createdOn) { this.createdOn = createdOn; }
}
