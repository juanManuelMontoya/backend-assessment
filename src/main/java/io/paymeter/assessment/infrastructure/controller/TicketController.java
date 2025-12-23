package io.paymeter.assessment.infrastructure.controller;

import io.paymeter.assessment.application.usecase.CalculateUseCase;
import io.paymeter.assessment.application.usecase.PayTicketUseCase;
import io.paymeter.assessment.application.usecase.RegisterTicketUseCase;
import io.paymeter.assessment.domain.ticket.Ticket;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("tickets")
@RequiredArgsConstructor
public class TicketController {

	private final RegisterTicketUseCase register;
	private final CalculateUseCase calculate;
	private final PayTicketUseCase pay;

	@PostMapping("/register/{plate}")
	public ResponseEntity<Ticket> register(@PathVariable String plate) {
		return ResponseEntity.ok(register.register(plate));
	}

	@PostMapping("/calculate/{plate}")
	public ResponseEntity<Ticket> calculate(@PathVariable String plate){
		return ResponseEntity.ok(calculate.calculate(plate));
	}

	@PutMapping("/pay/{plate}")
	public ResponseEntity<Ticket> payment(@PathVariable String plate){
		return ResponseEntity.ok(pay.payTicket(plate));
	}
}
