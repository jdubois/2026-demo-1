package com.jdubois.ticketmanager.web;

import org.hibernate.validator.constraints.URL;

import com.jdubois.ticketmanager.domain.TicketStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TicketRequest(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 300, message = "Le titre ne doit pas dépasser 300 caractères")
        String title,
        @NotBlank(message = "Le dépôt GitHub est obligatoire")
        @Size(max = 150, message = "Le dépôt GitHub ne doit pas dépasser 150 caractères")
        @Pattern(
                regexp = "^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$",
                message = "Le dépôt GitHub doit respecter le format propriétaire/dépôt")
        String repository,
        @NotBlank(message = "Le lien GitHub est obligatoire")
        @Size(max = 500, message = "Le lien GitHub ne doit pas dépasser 500 caractères")
        @URL(protocol = "https", message = "Le lien doit être une URL HTTPS valide")
        @Pattern(
                regexp = "^https://github\\.com/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+/issues/\\d+.*$",
                message = "Le lien doit pointer vers une issue GitHub")
        String link,
        @NotNull(message = "Le statut est obligatoire")
        TicketStatus status,
        @Positive(message = "L'assigné doit être valide")
        Long assigneeId) {
}
