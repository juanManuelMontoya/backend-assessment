package io.paymeter.assessment.application.usecase;

import io.paymeter.assessment.domain.exception.TicketNotFound;
import io.paymeter.assessment.domain.ticket.Ticket;
import io.paymeter.assessment.domain.ticket.gateway.TicketGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayTicketUseCase {

    private final TicketGateway gateway;

    public Ticket payTicket(String plate){
        Ticket ticket = gateway.findByPlate(plate).stream()
                .filter(t -> t.isActive())
                .findFirst()
                .orElse(null);
        if(ticket == null){
            throw new TicketNotFound("The plate hasn't registered");
        }
        if (ticket.getExitTime() == null || ticket.getTotalAmount().doubleValue() <= 0)
            throw new IllegalArgumentException("You must have the departure time and the amount to pay in order to perform this action");
        ticket.setActive(false);
        return gateway.save(ticket);
    }


}
