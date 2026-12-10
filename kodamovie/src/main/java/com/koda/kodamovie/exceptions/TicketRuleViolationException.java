package com.koda.kodamovie.exceptions;

public class TicketRuleViolationException extends RuntimeException {
    public TicketRuleViolationException(String message) {
        super(message);
    }
}
