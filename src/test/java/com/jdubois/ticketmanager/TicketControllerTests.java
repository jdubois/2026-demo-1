package com.jdubois.ticketmanager;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.jdubois.ticketmanager.repository.TicketRepository;
import com.jdubois.ticketmanager.repository.UserRepository;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class TicketControllerTests {

    private static final String TEST_LINK = "https://github.com/spring-projects/spring-boot/issues/999999";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    @AfterEach
    void cleanup() {
        ticketRepository.findByLink(TEST_LINK).ifPresent(ticketRepository::delete);
    }

    @Test
    void shouldReturnSeededTickets() throws Exception {
        mockMvc.perform(get("/api/tickets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(10))))
                .andExpect(jsonPath("$[*].link", hasItem("https://github.com/DSpace/DSpace/issues/8577")));
    }

    @Test
    void shouldReturnAssignableUsers() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].username", hasItems("julien", "alice", "bob")));
    }

    @Test
    void shouldCreateUpdateChangeStatusAndDeleteTicket() throws Exception {
        Long julienId = userRepository.findByUsername("julien").orElseThrow().getId();
        Long aliceId = userRepository.findByUsername("alice").orElseThrow().getId();
        Long bobId = userRepository.findByUsername("bob").orElseThrow().getId();

        String createPayload = """
                {
                  "title": "Improve Spring Boot sample documentation",
                  "repository": "spring-projects/spring-boot",
                  "link": "%s",
                  "status": "NEW",
                  "assigneeId": %d
                }
                """.formatted(TEST_LINK, julienId);

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.repository").value("spring-projects/spring-boot"))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.assignee.username").value("julien"));

        Long id = ticketRepository.findByLink(TEST_LINK).orElseThrow().getId();

        String updatePayload = """
                {
                  "title": "Improve Spring Boot guide for first-time contributors",
                  "repository": "spring-projects/spring-boot",
                  "link": "%s",
                  "status": "SHORTLISTED",
                  "assigneeId": %d
                }
                """.formatted(TEST_LINK, aliceId);

        mockMvc.perform(put("/api/tickets/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Improve Spring Boot guide for first-time contributors"))
                .andExpect(jsonPath("$.status").value("SHORTLISTED"))
                .andExpect(jsonPath("$.assignee.username").value("alice"));

        mockMvc.perform(patch("/api/tickets/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"WORKING\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WORKING"));

        mockMvc.perform(patch("/api/tickets/{id}/assignee", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"assigneeId\":%d}".formatted(bobId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignee.username").value("bob"));

        mockMvc.perform(delete("/api/tickets/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectUnknownAssignee() throws Exception {
        mockMvc.perform(patch("/api/tickets/{id}/assignee", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"assigneeId\":999999999}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectInvalidTicket() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "repository": "not-a-repository",
                                  "link": "http://example.com/not-github",
                                  "status": "NEW"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La validation a échoué"));
    }
}
