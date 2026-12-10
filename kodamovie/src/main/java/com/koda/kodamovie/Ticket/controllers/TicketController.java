package com.koda.kodamovie.Ticket.controllers;

import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodamovie.Ticket.dtos.CreateTicketRequest;
import com.koda.kodamovie.Ticket.dtos.TicketPageResponse;
import com.koda.kodamovie.Ticket.dtos.TicketResponse;
import com.koda.kodamovie.Ticket.dtos.UpdateTicketRequest;
import com.koda.kodamovie.Ticket.services.TicketService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Ticket", description = "Ticket Management API")
@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = Objects.requireNonNull(service);
    }

    @Operation(summary = "Get Ticket by ID", description = "Info Ticket by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ticket found"),
            @ApiResponse(responseCode = "400", description = "Invalid Ticket ID"),
            @ApiResponse(responseCode = "404", description = "Ticket not found")
    })

    // Get By Id
    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> findById(@PathVariable long id) {
        // var product = service.findById(id);

        TicketResponse response = service.findById(id);
        // var response = ProductResponse.from(product.get());

        // return ResponseEntity.ok(response);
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
        // TODO: process POST request
        TicketResponse created = service.createTicket(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Update Ticket", description = "Update existing ticket")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ticket updated"),
            @ApiResponse(responseCode = "400", description = "Invalid Properties"),
            @ApiResponse(responseCode = "404", description = "Not Found")
    })

    // Update
    @PutMapping("/{id}")
    public ResponseEntity<TicketResponse> updateTicket(
            @PathVariable long id,
            @Valid @RequestBody UpdateTicketRequest request) {
        // TODO: process PUT request
        TicketResponse updated = service.updateTicket(id, request);

        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Delete Ticket", description = "Delete existing ticket")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Ticket deleted"),
            @ApiResponse(responseCode = "404", description = "Not Found")
    })

    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable long id) {
        service.deleteTicket(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get All Ticket", description = "Info All Ticket")
    @ApiResponse(responseCode = "200", description = "All Ticket")
    // Pagination
    @GetMapping
    public ResponseEntity<TicketPageResponse<TicketResponse>> getTicketsAfter(
            @RequestParam(required = false, defaultValue = "0") Long afterId,
            @RequestParam(required = false, defaultValue = "10") @Min(1) @Max(100) Integer limit) {
        TicketPageResponse<TicketResponse> response = service.getTicketAfter(afterId, limit);

        return ResponseEntity.ok(response);
    }

}
