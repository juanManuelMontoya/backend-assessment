package io.paymeter.assessment.application.usecase;

import io.paymeter.assessment.domain.exception.TicketExistException;
import io.paymeter.assessment.domain.ticket.Ticket;
import io.paymeter.assessment.domain.ticket.gateway.TicketGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterTicketUseCaseTest {

    @Mock
    private TicketGateway gateway;

    @InjectMocks
    private RegisterTicketUseCase registerTicketUseCase;

    @Test
    void shouldRegisterTicket_whenNoActiveTicketExists() {
        when(gateway.findByPlate("ABC123"))
                .thenReturn(List.of());

        when(gateway.save(any(Ticket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Ticket result = registerTicketUseCase.register("ABC123");

        assertNotNull(result);
        assertEquals("ABC123", result.getPlate());
        assertTrue(result.isActive());
        assertEquals(BigDecimal.ZERO, result.getTotalAmount());
        assertNotNull(result.getEntryTime());
        verify(gateway).save(any(Ticket.class));
    }

    @Test
    void shouldThrowException_whenActiveTicketExists() {
        Ticket activeTicket = new Ticket();
        activeTicket.setPlate("ABC123");
        activeTicket.setActive(true);
        activeTicket.setEntryTime(Instant.now());

        when(gateway.findByPlate("ABC123"))
                .thenReturn(List.of(activeTicket));

        assertThrows(
                TicketExistException.class,
                () -> registerTicketUseCase.register("ABC123")
        );

        verify(gateway, never()).save(any());
    }

    @Test
    void shouldIgnoreInactiveTickets_andRegisterNewOne() {
        Ticket inactiveTicket = new Ticket();
        inactiveTicket.setPlate("ABC123");
        inactiveTicket.setActive(false);

        when(gateway.findByPlate("ABC123"))
                .thenReturn(List.of(inactiveTicket));

        when(gateway.save(any(Ticket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Ticket result = registerTicketUseCase.register("ABC123");

        assertTrue(result.isActive());
        verify(gateway).save(any(Ticket.class));
    }
}
