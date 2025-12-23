package io.paymeter.assessment.application.usecase;

import io.paymeter.assessment.domain.exception.TicketNotFound;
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
class PayTicketUseCaseTest {

    @Mock
    private TicketGateway gateway;

    @InjectMocks
    private PayTicketUseCase payTicketUseCase;

    @Test
    void shouldPayTicketSuccessfully_whenTicketIsValid() {
        Ticket ticket = new Ticket();
        ticket.setPlate("ABC123");
        ticket.setActive(true);
        ticket.setExitTime(Instant.now());
        ticket.setTotalAmount(BigDecimal.valueOf(5000));

        when(gateway.findByPlate("ABC123"))
                .thenReturn(List.of(ticket));

        when(gateway.save(any(Ticket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Ticket result = payTicketUseCase.payTicket("ABC123");

        assertNotNull(result);
        assertFalse(result.isActive());
        verify(gateway).save(ticket);
    }

    @Test
    void shouldThrowTicketNotFound_whenNoActiveTicketExists() {
        when(gateway.findByPlate("NOTFOUND"))
                .thenReturn(List.of());

        assertThrows(
                TicketNotFound.class,
                () -> payTicketUseCase.payTicket("NOTFOUND")
        );

        verify(gateway, never()).save(any());
    }

    @Test
    void shouldThrowException_whenExitTimeIsNull() {
        Ticket ticket = new Ticket();
        ticket.setPlate("EXITNULL");
        ticket.setActive(true);
        ticket.setExitTime(null);
        ticket.setTotalAmount(BigDecimal.valueOf(3000));

        when(gateway.findByPlate("EXITNULL"))
                .thenReturn(List.of(ticket));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> payTicketUseCase.payTicket("EXITNULL")
        );

        assertTrue(exception.getMessage().contains("departure time"));
        verify(gateway, never()).save(any());
    }

    @Test
    void shouldThrowException_whenTotalAmountIsZero() {
        Ticket ticket = new Ticket();
        ticket.setPlate("ZEROAMOUNT");
        ticket.setActive(true);
        ticket.setExitTime(Instant.now());
        ticket.setTotalAmount(BigDecimal.ZERO);

        when(gateway.findByPlate("ZEROAMOUNT"))
                .thenReturn(List.of(ticket));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> payTicketUseCase.payTicket("ZEROAMOUNT")
        );
        assertTrue(exception.getMessage().contains("amount"));
        verify(gateway, never()).save(any());
    }
}
