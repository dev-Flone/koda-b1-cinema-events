package com.koda.kodamovie.Ticket.dtos;

import java.math.BigDecimal;

import com.koda.kodamovie.Ticket.models.Tickets;

public record TicketResponse(
        long id,
        String eventName,
        BigDecimal price,
        int availableStock) {
    public static TicketResponse from(Tickets ticket) {
        return new TicketResponse(
                ticket.id(),
                ticket.eventName(),
                ticket.price(),
                ticket.availableStock());
    };
};
