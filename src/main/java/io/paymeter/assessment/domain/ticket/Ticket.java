package io.paymeter.assessment.domain.ticket;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Ticket {
    private Long id;
    private String plate;
    private Instant entryTime;
    private Instant exitTime;
    private BigDecimal totalAmount;
    private boolean active;
}
