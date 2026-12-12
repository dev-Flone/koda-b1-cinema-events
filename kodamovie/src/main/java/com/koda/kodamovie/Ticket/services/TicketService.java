package com.koda.kodamovie.ticket.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodamovie.common.aspect.TrackExecutionTime;
import com.koda.kodamovie.exceptions.TicketRuleViolationException;
import com.koda.kodamovie.ticket.configs.TicketProperties;
import com.koda.kodamovie.ticket.exceptions.InvalidTicketRequestException;
import com.koda.kodamovie.ticket.models.Ticket;
import com.koda.kodamovie.ticket.models.TicketPage;
import com.koda.kodamovie.ticket.repositories.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {

    // private static final int DEFAULT_LIMIT = 10;
    // private static final int MAX_LIMIT = 100;

    private final TicketRepository repository;
    private final TicketProperties properties;

    public Optional<Ticket> findByIdViaSelfInvocation(long id) {
        return this.findById(id);
    }

    // Find By Id
    @TrackExecutionTime
    @Transactional(readOnly = true)
    public Optional<Ticket> findById(long id) {

        validateId(id);

        return repository.findById(id);

    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public TicketPage findPage(Long afterId, int size) {
        if (afterId < 0)
            throw new InvalidTicketRequestException("Id cannot be negative");

        if (size < 1 || size > properties.maxPageSize())
            throw new InvalidTicketRequestException("Page size must be between 1 and 100");

        var pageable = PageRequest.of(0, size + 1);

        List<Ticket> results = repository.findByIdGreaterThanOrderByIdAsc(afterId, pageable);

        boolean hasMore = results.size() > size;

        List<Ticket> items = hasMore ? results.subList(0, size) : results;

        Long nextCursor = hasMore ? items.getLast().getId() : null;

        return new TicketPage(items, nextCursor);
    }

    // Save
    @TrackExecutionTime
    @Transactional
    public Ticket create(String eventName, BigDecimal price, int availableStock) {

        validatePrice(price);

        Ticket ticket = new Ticket(normalizedName(eventName), price, availableStock);

        return repository.save(ticket);

    }

    // Update
    @TrackExecutionTime
    @Transactional
    public Optional<Ticket> update(long id, String eventName, BigDecimal price, int availableStock) {

        validateId(id);
        validatePrice(price);

        return repository.findById(id)
                .map(ticket -> {
                    ticket.updateDetails(normalizedName(eventName), price, availableStock);
                    return repository.save(ticket);
                });

    }

    // Delete
    @TrackExecutionTime
    @Transactional
    public boolean delete(long id) {

        validateId(id);

        return repository.findById(id)
                .map(ticket -> {
                    repository.delete(ticket);
                    return true;
                }).orElse(false);

    }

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
    private void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(properties.minPrice()) < 0)
            throw new TicketRuleViolationException("Minimum ticket price is IDR 100000");
    }

    private String normalizedName(String eventName) {
        return eventName == null ? null : eventName.trim();
    }

    private void validateId(long id) {
        if (id <= 0)
            throw new InvalidTicketRequestException("Ticket ID <= 0");
    }
};
