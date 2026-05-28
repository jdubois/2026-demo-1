package com.jdubois.ticketmanager.web;

import java.util.Arrays;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.jdubois.ticketmanager.domain.Ticket;
import com.jdubois.ticketmanager.domain.TicketStatus;
import com.jdubois.ticketmanager.domain.User;
import com.jdubois.ticketmanager.repository.TicketRepository;
import com.jdubois.ticketmanager.repository.UserRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public TicketController(TicketRepository ticketRepository, UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<TicketResponse> list() {
        return ticketRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(TicketResponse::from)
                .toList();
    }

    @GetMapping("/statuses")
    public List<TicketStatusResponse> statuses() {
        return Arrays.stream(TicketStatus.values())
                .map(TicketStatusResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public TicketResponse get(@PathVariable Long id) {
        return TicketResponse.from(findTicket(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public TicketResponse create(@Valid @RequestBody TicketRequest request) {
        if (ticketRepository.existsByLink(normalize(request.link()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A ticket with this GitHub link already exists");
        }

        Ticket ticket = new Ticket(
                normalize(request.title()),
                normalize(request.repository()),
                normalize(request.link()),
                request.status(),
                findAssignee(request.assigneeId()));
        return TicketResponse.from(ticketRepository.save(ticket));
    }

    @PutMapping("/{id}")
    @Transactional
    public TicketResponse update(@PathVariable Long id, @Valid @RequestBody TicketRequest request) {
        Ticket ticket = findTicket(id);
        if (ticketRepository.existsByLinkAndIdNot(normalize(request.link()), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A ticket with this GitHub link already exists");
        }

        apply(request, ticket);
        return TicketResponse.from(ticketRepository.save(ticket));
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public TicketResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody TicketStatusUpdateRequest request) {
        Ticket ticket = findTicket(id);
        ticket.setStatus(request.status());
        return TicketResponse.from(ticketRepository.save(ticket));
    }

    @PatchMapping("/{id}/assignee")
    @Transactional
    public TicketResponse updateAssignee(
            @PathVariable Long id,
            @Valid @RequestBody TicketAssigneeUpdateRequest request) {
        Ticket ticket = findTicket(id);
        ticket.setAssignee(findAssignee(request.assigneeId()));
        return TicketResponse.from(ticketRepository.save(ticket));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable Long id) {
        Ticket ticket = findTicket(id);
        ticketRepository.delete(ticket);
    }

    private Ticket findTicket(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found"));
    }

    private void apply(TicketRequest request, Ticket ticket) {
        ticket.setTitle(normalize(request.title()));
        ticket.setRepository(normalize(request.repository()));
        ticket.setLink(normalize(request.link()));
        ticket.setStatus(request.status());
        ticket.setAssignee(findAssignee(request.assigneeId()));
    }

    private String normalize(String value) {
        return value == null ? null : value.strip();
    }

    private User findAssignee(Long assigneeId) {
        if (assigneeId == null) {
            return null;
        }

        return userRepository.findById(assigneeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Assignee not found"));
    }
}
