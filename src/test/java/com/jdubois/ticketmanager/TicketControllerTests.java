package com.jdubois.ticketmanager;

import static org.hamcrest.Matchers.hasItem;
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

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class TicketControllerTests {

    private static final String TEST_LINK = "https://github.com/spring-projects/spring-boot/issues/999999";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketRepository ticketRepository;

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
    void shouldCreateUpdateChangeStatusAndDeleteTicket() throws Exception {
        String createPayload = """
                {
                  "title": "Improve Spring Boot sample documentation",
                  "repository": "spring-projects/spring-boot",
                  "link": "%s",
                  "status": "NEW"
                }
                """.formatted(TEST_LINK);

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.repository").value("spring-projects/spring-boot"))
                .andExpect(jsonPath("$.status").value("NEW"));

        Long id = ticketRepository.findByLink(TEST_LINK).orElseThrow().getId();

        String updatePayload = """
                {
                  "title": "Improve Spring Boot guide for first-time contributors",
                  "repository": "spring-projects/spring-boot",
                  "link": "%s",
                  "status": "SHORTLISTED"
                }
                """.formatted(TEST_LINK);

        mockMvc.perform(put("/api/tickets/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Improve Spring Boot guide for first-time contributors"))
                .andExpect(jsonPath("$.status").value("SHORTLISTED"));

        mockMvc.perform(patch("/api/tickets/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"WORKING\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WORKING"));

        mockMvc.perform(delete("/api/tickets/{id}", id))
                .andExpect(status().isNoContent());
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
