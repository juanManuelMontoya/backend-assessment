package io.paymeter.assessment.infrastructure.controller;

import io.paymeter.assessment.application.usecase.CalculateUseCase;
import io.paymeter.assessment.application.usecase.PayTicketUseCase;
import io.paymeter.assessment.application.usecase.RegisterTicketUseCase;
import io.paymeter.assessment.domain.ticket.Ticket;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TicketController.class)
class TicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RegisterTicketUseCase register;

    @MockBean
    private CalculateUseCase calculate;

    @MockBean
    private PayTicketUseCase pay;

    private Ticket buildTicket() {
        Ticket ticket = new Ticket();
        ticket.setPlate("ABC123");
        ticket.setActive(true);
        ticket.setEntryTime(Instant.now());
        ticket.setTotalAmount(BigDecimal.ZERO);
        return ticket;
    }

    @Test
    void shouldRegisterTicket() throws Exception {
        Ticket ticket = buildTicket();

        when(register.register("ABC123")).thenReturn(ticket);

        mockMvc.perform(
                        post("/tickets/register/ABC123")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plate").value("ABC123"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldCalculateTicket() throws Exception {
        Ticket ticket = buildTicket();
        ticket.setTotalAmount(BigDecimal.valueOf(3000));
        ticket.setExitTime(Instant.now());

        when(calculate.calculate("ABC123")).thenReturn(ticket);

        mockMvc.perform(
                        post("/tickets/calculate/ABC123")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAmount").value(3000));
    }

    @Test
    void shouldPayTicket() throws Exception {
        Ticket ticket = buildTicket();
        ticket.setActive(false);
        ticket.setExitTime(Instant.now());
        ticket.setTotalAmount(BigDecimal.valueOf(5000));

        when(pay.payTicket("ABC123")).thenReturn(ticket);

        mockMvc.perform(
                        put("/tickets/pay/ABC123")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }
}
