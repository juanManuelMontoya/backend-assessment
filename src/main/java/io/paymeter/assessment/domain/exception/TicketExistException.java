package io.paymeter.assessment.domain.exception;

import lombok.Getter;

@Getter
public class TicketExistException extends RuntimeException {
    private String message;
    private int code;
    public TicketExistException(String message) {
        this.message = message;
        this.code = 409;
    }
}
