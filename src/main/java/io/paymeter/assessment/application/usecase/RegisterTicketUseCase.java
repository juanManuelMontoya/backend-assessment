package io.paymeter.assessment.application.usecase;

import io.paymeter.assessment.domain.exception.TicketExistException;
import io.paymeter.assessment.domain.ticket.Ticket;
import io.paymeter.assessment.domain.ticket.gateway.TicketGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RegisterTicketUseCase {

    private final TicketGateway gateway;

    public Ticket register(String plate){

        boolean hasActive = gateway.findByPlate(plate).stream().anyMatch(Ticket::isActive);

        if(hasActive){
            throw new TicketExistException("The plate was already exists with one ticket");
        }

        Ticket ticketSave = new Ticket();
        ticketSave.setPlate(plate);
        ticketSave.setActive(true);
        ticketSave.setEntryTime(Instant.now());
        ticketSave.setTotalAmount(BigDecimal.ZERO);
        return gateway.save(ticketSave);
    }



}
