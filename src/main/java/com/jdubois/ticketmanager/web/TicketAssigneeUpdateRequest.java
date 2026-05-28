package com.jdubois.ticketmanager.web;

import jakarta.validation.constraints.Positive;

public record TicketAssigneeUpdateRequest(@Positive Long assigneeId) {
}
