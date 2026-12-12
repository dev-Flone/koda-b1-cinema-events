package com.koda.kodamovie.ticket.attachments.services;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.Semaphore;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.koda.kodamovie.config.FileStorageProperties;
import com.koda.kodamovie.exceptions.AttachmentException;
import com.koda.kodamovie.exceptions.TicketNotFoundException;
import com.koda.kodamovie.storage.FileValidationService;
import com.koda.kodamovie.ticket.attachments.models.AttachmentDownload;
import com.koda.kodamovie.ticket.attachments.models.TicketAttachment;
import com.koda.kodamovie.ticket.attachments.repositories.AttachmentRepository;
import com.koda.kodamovie.ticket.repositories.TicketRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketAttachmentService {

    public final AttachmentRepository attachmentRepository;
    private final TicketRepository ticketRepository;
    private final FileValidationService validationService;
    private final FileStorageProperties storageProperties;

    private final Semaphore processingPermits = new Semaphore(4);

    @Transactional
    public TicketAttachment upload(long ticketId, MultipartFile file) {

        if (ticketId <= 0)
            throw new AttachmentException(HttpStatus.BAD_REQUEST, "Invalid ticket Id");

        var ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        var allowedType = validationService.validateRequest(file);

        if (!processingPermits.tryAcquire())
            throw new AttachmentException(HttpStatus.SERVICE_UNAVAILABLE,
                    "File processing is busy. Please try again later.");

        Path stagedFile = null;

        try {
            stagedFile = Files.createTempFile("kodamovie-upload", ".tmp");

            long actualSize = copyBounded(file, stagedFile);

            validationService.validateContent(stagedFile, allowedType);

            byte[] fileData = Files.readAllBytes(stagedFile);

            TicketAttachment attachment = new TicketAttachment();

            attachment.setId(UUID.randomUUID());
            attachment.setTicket(ticket);
            attachment.setOriginalName(file.getOriginalFilename());
            attachment.setContentType(allowedType.contentType());
            attachment.setFileSize(actualSize);
            attachment.setCreatedAt(Instant.now());
            attachment.setFileData(fileData);

            TicketAttachment saved = attachmentRepository.save(attachment);

            log.info("Attachment uploaded: fileId={}, ticketId={}, size={}", saved.getId(), ticketId, actualSize);

            return saved;

        } catch (IOException ex) {

            throw new UncheckedIOException("Unable to process attachment", ex);

        } finally {

            cleanUp(stagedFile);

            processingPermits.release();

        }

    }

    @Transactional(readOnly = true)
    public AttachmentDownload download(long ticketId, UUID fileId) {

        if (ticketId <= 0)
            throw new AttachmentException(HttpStatus.BAD_REQUEST, "Invalid ticket ID");

        if (!ticketRepository.existsById(ticketId))
            throw new TicketNotFoundException(ticketId);

        TicketAttachment attachment = attachmentRepository.findByIdAndTicketId(fileId, ticketId)
                .orElseThrow(() -> new AttachmentException(HttpStatus.NOT_FOUND, "Attachment Not Found"));

        byte[] fileData = attachment.getFileData();

        return new AttachmentDownload(attachment, new ByteArrayResource(fileData));

    }

    // Helper
    private long copyBounded(MultipartFile file, Path destination) throws IOException {

        long total = 0;
        long maximum = storageProperties.maxFileSizeBytes();

        try (
                var input = file.getInputStream();
                var ouput = Files.newOutputStream(destination)) {

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = input.read(buffer)) != -1) {

                if (total + bytesRead > maximum)
                    throw new AttachmentException(HttpStatus.CONTENT_TOO_LARGE, "File exceeds maximum allowed size");

                ouput.write(buffer, 0, bytesRead);
                total += bytesRead;
            }

        }

        if (total == 0)
            throw new AttachmentException(HttpStatus.BAD_REQUEST, "File must not be empty");

        return total;

    }

    private void cleanUp(Path stagedFile) {

        if (stagedFile == null)
            return;

        try {

            Files.deleteIfExists(stagedFile);

        } catch (Exception ex) {

            log.warn("Unable to clean upload staging file", ex);

        }

    }

}
