package com.jobportal.entity;

public enum ApplicationStatus {
    APPLIED("Applied", "bg-primary"),
    SHORTLISTED("Shortlisted", "bg-success"),
    REJECTED("Rejected", "bg-danger");

    private final String label;
    private final String badgeClass;

    ApplicationStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
