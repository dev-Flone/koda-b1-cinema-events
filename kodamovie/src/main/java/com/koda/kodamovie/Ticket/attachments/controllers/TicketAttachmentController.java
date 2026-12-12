package com.koda.kodamovie.ticket.attachments.controllers;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodamovie.ticket.attachments.dtos.TicketAttachmentResponse;
import com.koda.kodamovie.ticket.attachments.services.TicketAttachmentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Profile("dev")
@Tag(name = "Ticket Attachment", description = "Ticket Upload and Download API")
@RestController
@RequestMapping("/api/tickets/{ticketId}/attachments")
@RequiredArgsConstructor
public class TicketAttachmentController {

        private final TicketAttachmentService service;

        @Operation(summary = "Upload File", description = "Upload jpg, png, and docx")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "File Uploaded"),
                        @ApiResponse(responseCode = "400", description = "Invalid file type or size")
        })
        @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<TicketAttachmentResponse> upload(
                        @PathVariable long ticketId,
                        @RequestParam MultipartFile file) {

                var attachment = service.upload(ticketId, file);

                URI location = UriComponentsBuilder
                                .fromPath("api/tickets/{ticketId}/attachments/{fileId}/download")
                                .buildAndExpand(ticketId, attachment.getId())
                                .toUri();

                return ResponseEntity
                                .created(location)
                                .body(TicketAttachmentResponse.from(attachment));
        }

        @Operation(summary = "Download File", description = "Download existing file")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Ticket downloaded"),
                        @ApiResponse(responseCode = "404", description = "Not Found")
        })
        @GetMapping("/{fileId}/download")
        public ResponseEntity<Resource> getMethodName(
                        @PathVariable long ticketId,
                        @PathVariable UUID fileId) {

                var result = service.download(ticketId, fileId);
                var metadata = result.metadata();

                String disposition = ContentDisposition
                                .attachment()
                                .filename(
                                                metadata.getOriginalName(),
                                                StandardCharsets.UTF_8)
                                .build()
                                .toString();

                return ResponseEntity.ok()
                                .contentType(MediaType.parseMediaType(
                                                metadata.getContentType()))
                                .contentLength(metadata.getFileSize())
                                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                                .header("X-Content-Type-Options", "nosniff")
                                .cacheControl(CacheControl.noStore())
                                .body(result.resource());

        }

}
