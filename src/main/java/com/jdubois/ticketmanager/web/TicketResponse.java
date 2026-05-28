package com.jdubois.ticketmanager.web;

import com.jdubois.ticketmanager.domain.Ticket;
import com.jdubois.ticketmanager.domain.TicketStatus;

public record TicketResponse(Long id, String title, String repository, String link, TicketStatus status) {

    public static TicketResponse from(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getRepository(),
                ticket.getLink(),
                ticket.getStatus());
    }
}
