package com.jdubois.ticketmanager.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.jdubois.ticketmanager.domain.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Override
    @EntityGraph(attributePaths = "assignee")
    List<Ticket> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = "assignee")
    Optional<Ticket> findById(Long id);

    Optional<Ticket> findByLink(String link);

    boolean existsByLink(String link);

    boolean existsByLinkAndIdNot(String link, Long id);
}
