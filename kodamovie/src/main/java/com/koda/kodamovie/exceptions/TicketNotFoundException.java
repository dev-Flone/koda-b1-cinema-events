package com.koda.kodamovie.exceptions;

import com.koda.kodamovie.ticket.exceptions.ResourceNotFoundException;

public class TicketNotFoundException extends ResourceNotFoundException {
    public TicketNotFoundException(long id) {
        super("Ticket with ID: " + id + " was not found");
    }
}
