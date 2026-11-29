package com.lms.model;

import jakarta.persistence.*;
import java.time.DayOfWeek;

/** One weekly class of a faculty member, e.g. Monday period 2, "DBMS", "CSE-3A". */
@Entity
@Table(name = "timetable_slots",
       uniqueConstraints = @UniqueConstraint(columnNames = {"faculty_id", "day_of_week", "period_no"}))
public class TimetableSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "faculty_id")
    private User faculty;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false, length = 10)
    private DayOfWeek dayOfWeek;

    @Column(name = "period_no", nullable = false)
    private int periodNo;

    @Column(nullable = false, length = 80)
    private String subject;

    @Column(name = "class_name", nullable = false, length = 40)
    private String className;

    @Column(length = 30)
    private String room;

    public TimetableSlot() {}

    public TimetableSlot(User faculty, DayOfWeek dayOfWeek, int periodNo, String subject, String className, String room) {
        this.faculty = faculty;
        this.dayOfWeek = dayOfWeek;
        this.periodNo = periodNo;
        this.subject = subject;
        this.className = className;
        this.room = room;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getFaculty() { return faculty; }
    public void setFaculty(User faculty) { this.faculty = faculty; }
    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(DayOfWeek dayOfWeek) { this.dayOfWeek = dayOfWeek; }
    public int getPeriodNo() { return periodNo; }
    public void setPeriodNo(int periodNo) { this.periodNo = periodNo; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }
}
