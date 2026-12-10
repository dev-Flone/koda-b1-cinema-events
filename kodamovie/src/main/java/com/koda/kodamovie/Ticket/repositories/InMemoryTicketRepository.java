package com.koda.kodamovie.Ticket.repositories;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.koda.kodamovie.Ticket.models.Tickets;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Repository
public class InMemoryTicketRepository implements TicketRepository {
    private static final Logger log = LoggerFactory.getLogger(InMemoryTicketRepository.class);

    private final ConcurrentNavigableMap<Long, Tickets> tickets = new ConcurrentSkipListMap<>(
            Map.of(
                    1L, new Tickets(1L, "A7X", new BigDecimal(1800000), 387),
                    2L, new Tickets(2L, "Coldplay", new BigDecimal(1500000), 400),
                    3L, new Tickets(3L, "Kanye West", new BigDecimal(2100000), 500),
                    4L, new Tickets(4L, "Eminem", new BigDecimal(2000000), 278)));

    @PostConstruct
    public void initialize() {
        log.info("Ticket repository initialized with {} tickets", tickets.size());
    }

    // Untuk Generate Id
    private final AtomicLong idGenerator = new AtomicLong();

    @PreDestroy
    public void shutdown() {
        log.info("Ticket repository shutting down");
    }

    @Override
    public Optional<Tickets> findById(long id) {
        // TODO Auto-generated method stub
        return Optional.ofNullable(tickets.get(id));
    }

    @Override
    public List<Tickets> findAll() {
        // TODO Auto-generated method stub
        return new ArrayList<>(tickets.values());
    }

    @Override
    public Tickets save(Tickets ticket) {
        // TODO Auto-generated method stub
        Objects.requireNonNull(ticket, "Ticket is required.");

        if (ticket.id() > 0)
            throw new IllegalArgumentException("New ticket must not save have an existing ID.");

        while (true) {
            long newId = idGenerator.incrementAndGet();

            Tickets created = new Tickets(newId, ticket.eventName(), ticket.price(), ticket.availableStock());

            if (tickets.putIfAbsent(newId, created) == null)
                return created;
        }
    }

    // Pagination
    @Override
    public List<Tickets> findAfter(long afterId, int limit) {
        // TODO Auto-generated method stub
        if (afterId < 0 || limit <= 0 || limit > 100)
            throw new IllegalArgumentException("Invalid pagination parameter.");

        return tickets.tailMap(afterId, false)
                .values()
                .stream()
                .limit(limit)
                .toList();
    }

    @Override
    public boolean insertIfAbsent(Tickets ticket) {
        // TODO Auto-generated method stub
        Objects.requireNonNull(ticket, "Ticket is required");

        boolean inserted = tickets.putIfAbsent(ticket.id(), ticket) == null;

        if (inserted) {
            idGenerator.accumulateAndGet(ticket.id(), Math::max);
        }

        return inserted;
    }

    @Override
    public Optional<Tickets> update(Tickets ticket) {
        // TODO Auto-generated method stub
        Objects.requireNonNull(ticket, "Ticket is required.");

        if (ticket.id() <= 0)
            throw new IllegalArgumentException("Invalid ticket ID");

        Tickets prev = tickets.replace(ticket.id(), ticket);

        return prev == null ? Optional.empty() : Optional.of(ticket);
    }

    @Override
    public boolean deleteById(long id) {
        // TODO Auto-generated method stub
        return tickets.remove(id) != null;
    }
}
