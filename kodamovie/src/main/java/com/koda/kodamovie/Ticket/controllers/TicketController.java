package com.koda.kodamovie.ticket.controllers;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodamovie.exceptions.TicketNotFoundException;
import com.koda.kodamovie.ticket.dtos.CreateTicketRequest;
import com.koda.kodamovie.ticket.dtos.TicketPageResponse;
import com.koda.kodamovie.ticket.dtos.TicketResponse;
import com.koda.kodamovie.ticket.dtos.UpdateTicketRequest;
import com.koda.kodamovie.ticket.services.TicketService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;

// @CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Ticket", description = "Ticket Management API")
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {
        private final TicketService service;

        @Operation(summary = "Get Ticket by ID", description = "Info Ticket by ID")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Ticket found"),
                        @ApiResponse(responseCode = "400", description = "Invalid Ticket ID"),
                        @ApiResponse(responseCode = "404", description = "Ticket not found")
        })

        // Get By Id
        @GetMapping("/{id}")
        public ResponseEntity<TicketResponse> findById(@PathVariable long id) {

                if (id <= 0)
                        return ResponseEntity.badRequest().build();
                // var product = service.findById(id);

                // TicketResponse response = service.findById(id);
                // var response = ProductResponse.from(product.get());

                // return ResponseEntity.ok(response);
                return service.findById(id)
                                .map(ResponseEntity::ok)
                                .orElseThrow(() -> new TicketNotFoundException(id));
        }

        @Operation(summary = "Get All Ticket", description = "Get all ticket info")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Ticket found")
        })

        @GetMapping
        public ResponseEntity<TicketPageResponse> findPage(
                        @RequestParam(name = "afterId", defaultValue = "0") @PositiveOrZero long afterId,
                        @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(100) int size) {

                var response = service.findPage(afterId, size);

                return ResponseEntity.ok(response);
        }

        @Operation(summary = "Create New Ticket", description = "Create Ticket")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Ticket Created"),
                        @ApiResponse(responseCode = "400", description = "Invalid Properties")
        })

        // Create
        @PostMapping()
        public ResponseEntity<TicketResponse> create(
                        @Valid @RequestBody CreateTicketRequest request) {
                var response = service.create(
                                request.eventName(),
                                request.price(),
                                request.availableStock(),
                                request.categoryIds());

                URI location = UriComponentsBuilder
                                .fromPath("/api/tickets/{id}")
                                .buildAndExpand(response.id())
                                .toUri();

                return ResponseEntity.created(location).body(response);
        }

        @Operation(summary = "Update Ticket", description = "Update existing ticket")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Ticket updated"),
                        @ApiResponse(responseCode = "400", description = "Invalid Properties"),
                        @ApiResponse(responseCode = "404", description = "Not Found")
        })

        // Update
        @PutMapping("/{id}")
        public ResponseEntity<TicketResponse> update(
                        @PathVariable long id,
                        @Valid @RequestBody UpdateTicketRequest request) {

                return ResponseEntity
                                .of(service.update(id, request.eventName(), request.price(), request.availableStock())
                                                .map(TicketResponse::from));
        }

        @Operation(summary = "Delete Ticket", description = "Delete existing ticket")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Ticket deleted"),
                        @ApiResponse(responseCode = "404", description = "Not Found")
        })

        // Delete
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> delete(@PathVariable long id) {
                if (!service.delete(id))
                        throw new TicketNotFoundException(id);

                return ResponseEntity.noContent().build();
        }
}
