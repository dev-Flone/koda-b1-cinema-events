package com.koda.kodamovie.ticket.attachments.dtos;

import java.time.Instant;
import java.util.UUID;

import com.koda.kodamovie.ticket.attachments.models.TicketAttachment;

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
                attachment.getId(),
                attachment.getTicket().getId(),
                attachment.getOriginalName(),
                attachment.getContentType(),
                attachment.getFileSize(),
                attachment.getCreatedAt());

    }

}
