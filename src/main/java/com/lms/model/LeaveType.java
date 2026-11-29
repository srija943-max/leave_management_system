package com.lms.model;

public enum LeaveType {
    CASUAL("Casual leave"), SICK("Sick leave"), MEDICAL("Medical leave"),
    ON_DUTY("On duty"), PERSONAL("Personal"), OTHER("Other");

    private final String label;
    LeaveType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
