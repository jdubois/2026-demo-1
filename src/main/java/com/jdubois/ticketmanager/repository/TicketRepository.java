package com.jdubois.ticketmanager.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jdubois.ticketmanager.domain.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByLink(String link);

    boolean existsByLink(String link);

    boolean existsByLinkAndIdNot(String link, Long id);
}
