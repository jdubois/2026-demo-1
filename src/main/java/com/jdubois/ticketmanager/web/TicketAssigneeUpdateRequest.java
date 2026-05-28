package com.jdubois.ticketmanager.web;

import jakarta.validation.constraints.Positive;

public record TicketAssigneeUpdateRequest(
        @Positive(message = "L'assigné doit être valide")
        Long assigneeId) {
}
