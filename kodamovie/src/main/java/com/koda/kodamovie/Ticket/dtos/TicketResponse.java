package com.koda.kodamovie.ticket.dtos;

import java.math.BigDecimal;
import java.util.List;

import com.koda.kodamovie.ticket.models.Ticket;

public record TicketResponse(
        long id,
        String eventName,
        BigDecimal price,
        int availableStock,
        List<String> categories) {
    public static TicketResponse from(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getEventName(),
                ticket.getPrice(),
                ticket.getAvailableStock(),
                ticket.getCategories()
                        .stream()
                        .map(category -> category.getName())
                        .toList());
    };
};
