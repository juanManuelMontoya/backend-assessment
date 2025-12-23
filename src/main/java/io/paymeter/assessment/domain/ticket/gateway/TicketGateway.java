package io.paymeter.assessment.domain.ticket.gateway;

import io.paymeter.assessment.domain.ticket.Ticket;

import java.util.List;

public interface TicketGateway {

    Ticket save(Ticket ticket);

    List<Ticket> findByPlate(String plate);

}
