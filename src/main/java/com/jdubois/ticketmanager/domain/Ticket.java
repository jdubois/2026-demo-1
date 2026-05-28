package com.jdubois.ticketmanager.domain;

import org.hibernate.validator.constraints.URL;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(
        name = "ticket",
        indexes = {
            @Index(name = "idx_ticket_repository", columnList = "repository"),
            @Index(name = "idx_ticket_status", columnList = "status"),
            @Index(name = "idx_ticket_assignee", columnList = "assignee_id")
        })
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 300)
    private String title;

    @NotBlank
    @Column(nullable = false, length = 150)
    private String repository;

    @NotBlank
    @URL(protocol = "https")
    @Pattern(regexp = "^https://github\\.com/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+/issues/\\d+.*$")
    @Column(nullable = false, unique = true, length = 500)
    private String link;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketStatus status = TicketStatus.NEW;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id", foreignKey = @ForeignKey(name = "fk_ticket_assignee"))
    private User assignee;

    protected Ticket() {
    }

    public Ticket(String title, String repository, String link, TicketStatus status) {
        this(title, repository, link, status, null);
    }

    public Ticket(String title, String repository, String link, TicketStatus status, User assignee) {
        this.title = title;
        this.repository = repository;
        this.link = link;
        this.status = status == null ? TicketStatus.NEW : status;
        this.assignee = assignee;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getRepository() {
        return repository;
    }

    public void setRepository(String repository) {
        this.repository = repository;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status == null ? TicketStatus.NEW : status;
    }

    public User getAssignee() {
        return assignee;
    }

    public void setAssignee(User assignee) {
        this.assignee = assignee;
    }
}
