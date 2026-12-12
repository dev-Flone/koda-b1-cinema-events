package com.koda.kodamovie.ticket.dtos;

import java.math.BigDecimal;

import com.koda.kodamovie.ticket.models.Ticket;

public record TicketResponse(
        long id,
        String eventName,
        BigDecimal price,
        int availableStock) {
    public static TicketResponse from(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getEventName(),
                ticket.getPrice(),
                ticket.getAvailableStock());
    };
};
