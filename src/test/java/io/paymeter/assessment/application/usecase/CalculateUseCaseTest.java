package io.paymeter.assessment.application.usecase;

import io.paymeter.assessment.domain.exception.TicketNotFound;
import io.paymeter.assessment.domain.ticket.Ticket;
import io.paymeter.assessment.domain.ticket.gateway.TicketGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculateUseCaseTest {

    @Mock
    private TicketGateway gateway;

    @InjectMocks
    private CalculateUseCase calculateUseCase;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(
                calculateUseCase,
                "PRICE_HOUR",
                BigDecimal.valueOf(1500)
        );
    }

    @Test
    void shouldCalculateTotalAmount_whenActiveTicketExists() {
        Instant entryTime = Instant.now().minusSeconds(3600 * 2); // 2 horas

        Ticket activeTicket = new Ticket();
        activeTicket.setPlate("ABC123");
        activeTicket.setActive(true);
        activeTicket.setEntryTime(entryTime);
        activeTicket.setTotalAmount(BigDecimal.ZERO);

        when(gateway.findByPlate("ABC123"))
                .thenReturn(List.of(activeTicket));

        when(gateway.save(any(Ticket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Ticket result = calculateUseCase.calculate("ABC123");

        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(3000), result.getTotalAmount());
        assertNotNull(result.getExitTime());
        verify(gateway).save(activeTicket);
    }

    @Test
    void shouldChargeMinimumOneHour_whenLessThanOneHour() {
        Instant entryTime = Instant.now().minusSeconds(600);

        Ticket activeTicket = new Ticket();
        activeTicket.setPlate("XYZ789");
        activeTicket.setActive(true);
        activeTicket.setEntryTime(entryTime);

        when(gateway.findByPlate("XYZ789"))
                .thenReturn(List.of(activeTicket));

        when(gateway.save(any(Ticket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Ticket result = calculateUseCase.calculate("XYZ789");

        assertEquals(BigDecimal.valueOf(1500), result.getTotalAmount());
    }

    @Test
    void shouldThrowException_whenNoActiveTicketExists() {
        when(gateway.findByPlate("NOPE123"))
                .thenReturn(List.of());

        assertThrows(
                TicketNotFound.class,
                () -> calculateUseCase.calculate("NOPE123")
        );

        verify(gateway, never()).save(any());
    }
}
