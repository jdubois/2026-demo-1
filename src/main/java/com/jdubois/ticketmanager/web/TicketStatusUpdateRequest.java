package com.jdubois.ticketmanager.web;

import com.jdubois.ticketmanager.domain.TicketStatus;

import jakarta.validation.constraints.NotNull;

public record TicketStatusUpdateRequest(
        @NotNull(message = "Le statut est obligatoire")
        TicketStatus status) {
}
