package com.koda.kodamovie.ticket.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodamovie.category.models.Category;
import com.koda.kodamovie.category.repositories.CategoryRepository;
import com.koda.kodamovie.common.aspect.TrackExecutionTime;
import com.koda.kodamovie.exceptions.TicketRuleViolationException;
import com.koda.kodamovie.ticket.configs.TicketProperties;
import com.koda.kodamovie.ticket.dtos.TicketPageResponse;
import com.koda.kodamovie.ticket.dtos.TicketResponse;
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

    private final TicketRepository ticketRepository;
    private final TicketProperties properties;
    private final CategoryRepository categoryRepository;

    public Optional<TicketResponse> findByIdViaSelfInvocation(long id) {
        return this.findById(id);
    }

    // Find By Id
    @TrackExecutionTime
    @Transactional(readOnly = true)
    public Optional<TicketResponse> findById(long id) {

        validateId(id);

        return ticketRepository.findById(id).map(TicketResponse::from);

    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public TicketPageResponse findPage(Long afterId, int size) {

        if (afterId < 0)
            throw new InvalidTicketRequestException("Id cannot be negative");

        if (size < 1 || size > properties.maxPageSize())
            throw new InvalidTicketRequestException("Page size must be between 1 and 100");

        var pageable = PageRequest.of(0, size + 1);

        List<Ticket> results = ticketRepository.findByIdGreaterThanOrderByIdAsc(afterId, pageable);

        boolean hasMore = results.size() > size;

        List<Ticket> items = hasMore ? results.subList(0, size) : results;

        Long nextCursor = hasMore ? items.getLast().getId() : null;

        return TicketPageResponse.from(new TicketPage(items, nextCursor));
    }

    // Save
    @TrackExecutionTime
    @Transactional
    public TicketResponse create(String eventName, BigDecimal price, int availableStock, Set<Long> categoryIds) {

        validatePrice(price);

        List<Category> categories = categoryRepository.findAllById(categoryIds);

        if (categories.size() != categoryIds.size())
            throw new InvalidTicketRequestException("One or more category IDs do not exists");

        Ticket ticket = new Ticket(normalizedName(eventName), price, availableStock);

        ticket.getCategories().addAll(categories);

        Ticket saved = ticketRepository.save(ticket);

        return TicketResponse.from(saved);

    }

    // Update
    @TrackExecutionTime
    @Transactional
    public Optional<Ticket> update(long id, String eventName, BigDecimal price, int availableStock) {

        validateId(id);
        validatePrice(price);

        return ticketRepository.findById(id)
                .map(ticket -> {
                    ticket.updateDetails(normalizedName(eventName), price, availableStock);
                    return ticketRepository.save(ticket);
                });

    }

    // Delete
    @TrackExecutionTime
    @Transactional
    public boolean delete(long id) {

        validateId(id);

        return ticketRepository.findById(id)
                .map(ticket -> {
                    ticketRepository.delete(ticket);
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
            throw new TicketRuleViolationException("Minimum ticket price is Rp. 30.000");
    }

    private String normalizedName(String eventName) {
        return eventName == null ? null : eventName.trim();
    }

    private void validateId(long id) {
        if (id <= 0)
            throw new InvalidTicketRequestException("Ticket ID <= 0");
    }
};
