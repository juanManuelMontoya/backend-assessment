package io.paymeter.assessment.domain.exception;

import lombok.Getter;

@Getter
public class TicketNotFound extends RuntimeException {
    private String message;
    private int code;
    public TicketNotFound(String message) {
        this.message = message;
        this.code = 404;
    }
}
