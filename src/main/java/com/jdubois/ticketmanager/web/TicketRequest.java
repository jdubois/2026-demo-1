package com.jdubois.ticketmanager.web;

import org.hibernate.validator.constraints.URL;

import com.jdubois.ticketmanager.domain.TicketStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TicketRequest(
        @NotBlank @Size(max = 300) String title,
        @NotBlank @Size(max = 150) @Pattern(regexp = "^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$") String repository,
        @NotBlank @Size(max = 500) @URL(protocol = "https") @Pattern(regexp = "^https://github\\.com/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+/issues/\\d+.*$") String link,
        @NotNull TicketStatus status,
        @Positive Long assigneeId) {
}
