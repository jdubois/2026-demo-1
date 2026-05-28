package com.jdubois.ticketmanager.domain;

public enum TicketStatus {
    NEW("New lead"),
    SHORTLISTED("Shortlisted"),
    WORKING("Working"),
    DONE("Done");

    private final String label;

    TicketStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
