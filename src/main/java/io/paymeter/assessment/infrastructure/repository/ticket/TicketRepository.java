package io.paymeter.assessment.infrastructure.repository.ticket;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TicketRepository extends JpaRepository<TicketEntity, Long> {

    @Query("""
        select t from TicketEntity t
        where t.plate = :plate
        """)
    List<TicketEntity> findByPlate(@Param("plate") String plate);

}
