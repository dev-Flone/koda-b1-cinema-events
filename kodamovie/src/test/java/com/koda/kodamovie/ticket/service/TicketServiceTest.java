package com.koda.kodamovie.ticket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.koda.kodamovie.Ticket.configs.TicketProperties;
import com.koda.kodamovie.Ticket.models.Tickets;
import com.koda.kodamovie.Ticket.repositories.TicketRepository;
import com.koda.kodamovie.Ticket.services.TicketService;

@ExtendWith(MockitoExtension.class)
public class TicketServiceTest {

    @Mock
    private TicketRepository repository;
    private TicketService service;

    @BeforeEach
    void setup() {
        TicketProperties properties = new TicketProperties(new BigDecimal("1000"), 20);

        service = new TicketService(repository, properties);
    }

    @Test
    void shouldReturnTicketsWhenIdExists() {
        // Arrange
        Tickets Tickets = new Tickets(
                1L,
                "Keyboard",
                new BigDecimal("30000"), 5);

        when(repository.findById(1L))
                .thenReturn(Optional.of(Tickets));

        // ACT
        Optional<Tickets> result = service.findById(1);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(Tickets, result.orElseThrow());

        verify(repository).findById(1L);
    }

    @Test
    void shouldReturnEmptyWhenTicketDoesNotExists() {
        // Arrange
        when(repository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Tickets> result = service.findById(999L);

        // Assert
        assertTrue(result.isEmpty());
        verify(repository).findById(999L);
    }

}
