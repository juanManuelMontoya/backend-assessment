package io.paymeter.assessment.application.usecase;

import io.paymeter.assessment.domain.exception.TicketNotFound;
import io.paymeter.assessment.domain.ticket.Ticket;
import io.paymeter.assessment.domain.ticket.gateway.TicketGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class CalculateUseCase {
    @Value("${price.hour}")
    private BigDecimal PRICE_HOUR;
    private final TicketGateway gateway;

    public Ticket calculate(String plate){

        Ticket ticket = gateway.findByPlate(plate).stream()
                .filter(t -> t.isActive())
                .findFirst()
                .orElse(null);
        if(ticket == null){
            throw new TicketNotFound("The plate hasn't registered");
        }

        long hours = ChronoUnit.HOURS.between(ticket.getEntryTime(), Instant.now());

        if(hours == 0) hours = 1;

        ticket.setTotalAmount(PRICE_HOUR.multiply(BigDecimal.valueOf(hours)));
        ticket.setExitTime(Instant.now());
        return gateway.save(ticket);
    }

}
