package com.koda.kodamovie.Ticket.attachments.models;

import java.time.Instant;
import java.util.UUID;

public record TicketAttachment(

        UUID id,
        long ticketId,
        String originalName,
        String contentType,
        long fileSize,
        Instant createdAt

) {

}
