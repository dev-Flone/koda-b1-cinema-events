package com.koda.kodamovie.Ticket.attachments.services;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.Semaphore;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.koda.kodamovie.Ticket.attachments.models.AttachmentDownload;
import com.koda.kodamovie.Ticket.attachments.models.TicketAttachment;
import com.koda.kodamovie.Ticket.attachments.repositories.AttachmentRepository;
import com.koda.kodamovie.Ticket.repositories.TicketRepository;
import com.koda.kodamovie.config.FileStorageProperties;
import com.koda.kodamovie.exceptions.AttachmentException;
import com.koda.kodamovie.exceptions.TicketNotFoundException;
import com.koda.kodamovie.storage.FileStorageService;
import com.koda.kodamovie.storage.FileValidationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketAttachmentService {

    private static final Logger log = LoggerFactory.getLogger(TicketAttachmentService.class);

    public final AttachmentRepository attachmentRepository;

    private final TicketRepository ticketRepository;

    private final FileValidationService validationService;

    private final FileStorageService storageService;

    private final FileStorageProperties storageProperties;

    private final Semaphore processingPermits = new Semaphore(4);

    public TicketAttachment upload(long ticketId, MultipartFile file) {

        requireProduct(ticketId);

        var allowedType = validationService.validateRequest(file);

        if (!processingPermits.tryAcquire()) {

            throw new AttachmentException(HttpStatus.SERVICE_UNAVAILABLE,
                    "File processing is busy. Please try again later.");

        }

        Path stagedFile = null;

        try {
            stagedFile = Files.createTempFile("kodamovie-upload", ".tmp");

            long actualSize = copyBounded(file, stagedFile);

            validationService.validateContent(stagedFile, allowedType);

            UUID fileId = UUID.randomUUID();

            var attachment = new TicketAttachment(

                    fileId,
                    ticketId,
                    file.getOriginalFilename(),
                    allowedType.contentType(),
                    actualSize,
                    Instant.now()

            );

            storageService.store(fileId, stagedFile);

            try {

                if (!attachmentRepository.insertIfAbsent(attachment))
                    throw new IllegalStateException("Attachmnet identifier already exists");

            } catch (Exception ex) {

                try {

                    storageService.delete(fileId);

                } catch (IOException cleanupError) {

                    ex.addSuppressed(cleanupError);

                    log.error("Attachment compensation failed", cleanupError);

                }

                throw ex;

            }

            log.info("Attachment uploaded: fileId={}, ticketId={}, size={}", fileId, ticketId, actualSize);

            return attachment;

        } catch (IOException ex) {

            throw new UncheckedIOException("Unable to process attachment", ex);

        } finally {

            cleanUp(stagedFile);

            processingPermits.release();

        }

    }

    public AttachmentDownload download(long ticketId, UUID fileId) {

        requireProduct(ticketId);

        TicketAttachment attachment = attachmentRepository.findById(fileId)
                .filter(item -> item.ticketId() == ticketId)
                .orElseThrow(() -> new AttachmentException(HttpStatus.NOT_FOUND, "Attachment not found"));

        try {

            Resource resource = storageService.load(attachment.id());

            return new AttachmentDownload(attachment, resource);

        } catch (IOException ex) {

            throw new UncheckedIOException("Unable to load attachment", ex);

        }

    }

    // Helper
    private void requireProduct(long ticketId) {

        if (ticketId <= 0)
            throw new AttachmentException(HttpStatus.BAD_REQUEST, "Invalid ticket Id");

        ticketRepository.findById(ticketId).orElseThrow(() -> new TicketNotFoundException(ticketId));

    }

    private long copyBounded(MultipartFile file, Path destination) throws IOException {

        long total = 0;

        long maximum = storageProperties.maxFileSizeBytes();

        try (

                InputStream input = file.getInputStream();

                OutputStream output = Files.newOutputStream(destination);

        ) {

            byte[] buffer = new byte[8192];

            int bytesRead;

            while ((bytesRead = input.read(buffer)) != -1) {

                if (bytesRead > maximum)
                    throw new AttachmentException(HttpStatus.CONTENT_TOO_LARGE, "File exceeds maximum allowed size");

                output.write(buffer, 0, bytesRead);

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
