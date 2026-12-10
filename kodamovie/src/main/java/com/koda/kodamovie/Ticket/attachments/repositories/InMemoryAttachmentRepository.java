package com.koda.kodamovie.Ticket.attachments.repositories;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Repository;

import com.koda.kodamovie.Ticket.attachments.models.TicketAttachment;

@Repository
public class InMemoryAttachmentRepository implements AttachmentRepository {

    private final ConcurrentMap<UUID, TicketAttachment> attachments = new ConcurrentHashMap<>();

    @Override
    public boolean insertIfAbsent(TicketAttachment attachment) {

        return attachments.putIfAbsent(attachment.id(), attachment) == null;

    }

    @Override
    public Optional<TicketAttachment> findById(UUID id) {

        return Optional.ofNullable(attachments.get(id));

    }

}
