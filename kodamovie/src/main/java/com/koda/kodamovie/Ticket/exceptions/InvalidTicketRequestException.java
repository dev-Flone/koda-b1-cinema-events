package com.koda.kodamovie.ticket.exceptions;

public class InvalidTicketRequestException extends RuntimeException {
    public InvalidTicketRequestException(String message) {
        super(message);
    }
}
