package io.paymeter.assessment.infrastructure.repository.ticket;

import io.paymeter.assessment.domain.ticket.Ticket;
import io.paymeter.assessment.domain.ticket.gateway.TicketGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class TicketRepositoryAdapterIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void overrideProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private TicketGateway ticketGateway;

    @Test
    void shouldSaveAndFindTicketByPlate() {
        Ticket ticket = new Ticket();
        ticket.setPlate("ABC123");
        ticket.setActive(true);
        ticket.setEntryTime(Instant.now());
        ticket.setTotalAmount(BigDecimal.ZERO);

        ticketGateway.save(ticket);
        List<Ticket> result = ticketGateway.findByPlate("ABC123");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPlate()).isEqualTo("ABC123");
        assertThat(result.get(0).isActive()).isTrue();
    }
}
