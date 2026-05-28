package com.jdubois.ticketmanager.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.jdubois.ticketmanager.domain.Ticket;
import com.jdubois.ticketmanager.domain.TicketStatus;
import com.jdubois.ticketmanager.domain.User;
import com.jdubois.ticketmanager.repository.TicketRepository;
import com.jdubois.ticketmanager.repository.UserRepository;

@Configuration
public class TicketDataInitializer {

    private static final List<String> DEFAULT_USERNAMES = List.of("julien", "alice", "bob");

    @Bean
    CommandLineRunner seedTickets(TicketRepository ticketRepository, UserRepository userRepository) {
        return args -> {
            List<User> users = seedUsers(userRepository);

            if (ticketRepository.count() > 0) {
                return;
            }

            ticketRepository.saveAll(List.of(
                    new Ticket(
                            "Bundles endpoint has incorrect \"self link\" (appears for item pages)",
                            "DSpace/DSpace",
                            "https://github.com/DSpace/DSpace/issues/8577",
                            TicketStatus.NEW,
                            assignee(users, 0)),
                    new Ticket(
                            "Duplicate sort fields in discovery.xml",
                            "DSpace/DSpace",
                            "https://github.com/DSpace/DSpace/issues/9104",
                            TicketStatus.NEW,
                            assignee(users, 1)),
                    new Ticket(
                            "Error Message Could be Improved for `http_file`",
                            "bazelbuild/bazel",
                            "https://github.com/bazelbuild/bazel/issues/16375",
                            TicketStatus.NEW,
                            assignee(users, 2)),
                    new Ticket(
                            "The `label_flag`, `label_setting` rules have no reference documentation",
                            "bazelbuild/bazel",
                            "https://github.com/bazelbuild/bazel/issues/16128",
                            TicketStatus.NEW,
                            assignee(users, 3)),
                    new Ticket(
                            "Record remove-imported-users events in Admin Events",
                            "keycloak/keycloak",
                            "https://github.com/keycloak/keycloak/issues/9769",
                            TicketStatus.NEW,
                            assignee(users, 4)),
                    new Ticket(
                            "kc_locale parameter not working as expected in keycloak 25",
                            "keycloak/keycloak",
                            "https://github.com/keycloak/keycloak/issues/36116",
                            TicketStatus.NEW,
                            assignee(users, 5)),
                    new Ticket(
                            "[Task] Some of the sample guidance conforms to business usage",
                            "apache/dubbo",
                            "https://github.com/apache/dubbo/issues/13859",
                            TicketStatus.NEW,
                            assignee(users, 6)),
                    new Ticket(
                            "[BUG] Questions about Dubbo Adaptive Load Balance",
                            "apache/dubbo",
                            "https://github.com/apache/dubbo/issues/15810",
                            TicketStatus.NEW,
                            assignee(users, 7)),
                    new Ticket(
                            "[Bug] [UI] The task home page does not display the rate indicators, but they are clearly shown.",
                            "apache/seatunnel",
                            "https://github.com/apache/seatunnel/issues/10547",
                            TicketStatus.NEW,
                            assignee(users, 8)),
                    new Ticket(
                            "[Docs] Improve Kubernetes documentation with managed platform deployment guides",
                            "apache/seatunnel",
                            "https://github.com/apache/seatunnel/issues/10927",
                            TicketStatus.NEW,
                            assignee(users, 9))));
        };
    }

    private List<User> seedUsers(UserRepository userRepository) {
        return DEFAULT_USERNAMES.stream()
                .map(username -> userRepository.findByUsername(username)
                        .orElseGet(() -> userRepository.save(new User(username))))
                .toList();
    }

    private User assignee(List<User> users, int index) {
        return users.get(index % users.size());
    }
}
