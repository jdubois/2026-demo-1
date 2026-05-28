package com.jdubois.ticketmanager.web;

import com.jdubois.ticketmanager.domain.TicketStatus;

public record TicketStatusResponse(TicketStatus value, String label) {

    public static TicketStatusResponse from(TicketStatus status) {
        return new TicketStatusResponse(status, status.getLabel());
    }
}
