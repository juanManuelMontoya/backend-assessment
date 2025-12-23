package io.paymeter.assessment.infrastructure.repository.ticket;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.paymeter.assessment.domain.ticket.Ticket;
import io.paymeter.assessment.domain.ticket.gateway.TicketGateway;
import io.paymeter.assessment.infrastructure.repository.helper.JpaAdapterOperations;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class TicketRepositoryAdapter extends JpaAdapterOperations<Ticket, TicketEntity, Long, TicketRepository>
        implements TicketGateway {

    private ObjectMapper objectMapper;

    public TicketRepositoryAdapter(TicketRepository repository, ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.convertValue(d, Ticket.class));
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public List<Ticket> findByPlate(String plate) {
        return repository.findByPlate(plate).stream().map(t -> mapTicket(t))
                .collect(Collectors.toList());
    }

    private Ticket mapTicket(TicketEntity entity){
        Ticket ticket = new Ticket();
        ticket.setId(entity.getId());
        ticket.setPlate(entity.getPlate());
        ticket.setActive(entity.isActive());
        ticket.setTotalAmount(entity.getTotalAmount());
        ticket.setEntryTime(entity.getEntryTime());
        ticket.setExitTime(entity.getExitTime());
        return ticket;
    }
}
