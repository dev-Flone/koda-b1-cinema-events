package com.koda.kodamovie.Ticket.attachments.repositories;

import java.util.Optional;
import java.util.UUID;

import com.koda.kodamovie.Ticket.attachments.models.TicketAttachment;

public interface AttachmentRepository {

    boolean insertIfAbsent(TicketAttachment attachment);

    Optional<TicketAttachment> findById(UUID id);

}
