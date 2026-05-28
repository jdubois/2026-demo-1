package com.jdubois.ticketmanager.web;

import com.jdubois.ticketmanager.domain.Ticket;
import com.jdubois.ticketmanager.domain.TicketStatus;
import com.jdubois.ticketmanager.domain.User;

public record TicketResponse(
        Long id,
        String title,
        String repository,
        String link,
        TicketStatus status,
        UserResponse assignee) {

    public static TicketResponse from(Ticket ticket) {
        User assignee = ticket.getAssignee();
        return new TicketResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getRepository(),
                ticket.getLink(),
                ticket.getStatus(),
                assignee == null ? null : UserResponse.from(assignee));
    }
}
