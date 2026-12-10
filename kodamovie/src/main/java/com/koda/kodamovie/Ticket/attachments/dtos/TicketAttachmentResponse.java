package com.koda.kodamovie.Ticket.attachments.dtos;

import java.time.Instant;
import java.util.UUID;

import com.koda.kodamovie.Ticket.attachments.models.TicketAttachment;

public record TicketAttachmentResponse(

        UUID id,
        long ticketId,
        String originalFileName,
        String contentType,
        long fileSize,
        Instant createdAt

) {

    public static TicketAttachmentResponse from(TicketAttachment attachment) {

        return new TicketAttachmentResponse(
                attachment.id(),
                attachment.ticketId(),
                attachment.originalName(),
                attachment.contentType(),
                attachment.fileSize(),
                attachment.createdAt());

    }

}
