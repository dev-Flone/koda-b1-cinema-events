package com.koda.kodamovie.ticket.repositories;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodamovie.ticket.models.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // List<Tickets> findAll();

    // Optional<Tickets> findById(long id);

    // List<Tickets> findAfter(long afterId, int limit);

    // Tickets save(Tickets ticket);

    // boolean insertIfAbsent(Tickets ticket);

    // Optional<Tickets> update(Tickets ticket);

    // boolean deleteById(long id);

    List<Ticket> findByIdGreaterThanOrderByIdAsc(Long afterId, Pageable pageable);
}
