package com.koda.kodamovie.ticket.attachments.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodamovie.ticket.attachments.models.TicketAttachment;

public interface AttachmentRepository extends JpaRepository<TicketAttachment, UUID> {

    Optional<TicketAttachment> findByIdAndTicketId(UUID id, Long ticketId);

}
