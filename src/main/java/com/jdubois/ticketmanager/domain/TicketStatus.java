package com.jdubois.ticketmanager.domain;

public enum TicketStatus {
    NEW("Nouveau"),
    SHORTLISTED("Présélectionné"),
    WORKING("En cours"),
    DONE("Terminé");

    private final String label;

    TicketStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
