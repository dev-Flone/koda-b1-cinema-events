package com.koda.kodamovie.Ticket.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.koda.kodamovie.Ticket.configs.TicketProperties;
import com.koda.kodamovie.Ticket.dtos.CreateTicketRequest;
import com.koda.kodamovie.Ticket.dtos.TicketPageResponse;
import com.koda.kodamovie.Ticket.dtos.TicketResponse;
import com.koda.kodamovie.Ticket.dtos.UpdateTicketRequest;
import com.koda.kodamovie.Ticket.exceptions.InvalidTicketRequestException;
import com.koda.kodamovie.Ticket.exceptions.ResourceNotFoundException;
import com.koda.kodamovie.Ticket.models.Tickets;
import com.koda.kodamovie.Ticket.repositories.TicketRepository;
import com.koda.kodamovie.common.aspect.TrackExecutionTime;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {

    // private static final int DEFAULT_LIMIT = 10;
    // private static final int MAX_LIMIT = 100;

    private final TicketRepository repository;
    private final TicketProperties properties;

    public TicketResponse findByIdViaSelfInvocation(long id) {
        return this.findById(id);
    }

    // Find By Id
    @TrackExecutionTime
    public TicketResponse findById(long id) {
        if (id <= 0)
            throw new IllegalArgumentException("Invalid ticket ID");

        Tickets ticket = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with ID: " + id));

        return toResponse(ticket);
    }

    // Find All
    public List<Tickets> findAll() {
        return repository.findAll();
    }

    // Save
    @TrackExecutionTime
    public TicketResponse createTicket(CreateTicketRequest request) {
        Tickets created = new Tickets(0L, request.eventName().trim(), request.price(), request.availableStock());

        return toResponse(repository.save(created));
    }

    // Update
    @TrackExecutionTime
    public TicketResponse updateTicket(long id, UpdateTicketRequest request) {
        if (id <= 0)
            throw new IllegalArgumentException("Invalid ticket ID");

        Tickets ticket = new Tickets(id, request.eventName(), request.price(), request.availableStock());

        Tickets updated = repository.update(ticket)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with ID: " + id));

        return toResponse(updated);
    }

    // Delete
    @TrackExecutionTime
    public void deleteTicket(long id) {
        if (id <= 0)
            throw new IllegalArgumentException("Invalid ticket ID");

        if (!repository.deleteById(id))
            throw new ResourceNotFoundException("Ticket not found with ID: " + id);
    }

    // Pagination
    @TrackExecutionTime
    public TicketPageResponse<TicketResponse> getTicketAfter(Long afterId, Integer limit) {
        if (afterId < 0)
            throw new InvalidTicketRequestException("Cannot be negative");

        List<Tickets> results = repository.findAfter(afterId, limit + 1);

        boolean hasMore = results.size() > limit;

        List<TicketResponse> items = (hasMore ? results.subList(0, limit) : results).stream().map(TicketResponse::from)
                .toList();

        Long nextCursor = hasMore ? items.getLast().id() : null;

        return new TicketPageResponse<>(items, nextCursor, hasMore);

    };

    // // Helper
    // private void validateTicket(Tickets ticket) {
    // if (ticket == null)
    // throw new IllegalArgumentException("Ticket is required");

    // if (ticket.eventName() == null || ticket.eventName().isBlank())
    // throw new IllegalArgumentException("EventName is required");

    // if (ticket.price() == null || ticket.price().compareTo(BigDecimal.ZERO) <= 0)
    // throw new IllegalArgumentException("Price must be greater than zero");

    // if (ticket.availableStock() < 0)
    // throw new IllegalArgumentException("Available stock cannot be negative");
    // }

    // Helper
    private TicketResponse toResponse(Tickets ticket) {
        return new TicketResponse(
                ticket.id(),
                ticket.eventName(),
                ticket.price(),
                ticket.availableStock());
    }
};
