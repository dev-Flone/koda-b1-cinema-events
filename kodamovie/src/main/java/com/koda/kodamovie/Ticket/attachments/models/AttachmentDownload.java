package com.koda.kodamovie.Ticket.attachments.models;

import org.springframework.core.io.Resource;

public record AttachmentDownload(

        TicketAttachment metadata,

        Resource resource

) {

}
