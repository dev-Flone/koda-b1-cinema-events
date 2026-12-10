package com.koda.kodamovie.ticket.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.koda.kodamovie.Ticket.controllers.TicketController;
import com.koda.kodamovie.Ticket.dtos.CreateTicketRequest;
import com.koda.kodamovie.Ticket.models.Tickets;
import com.koda.kodamovie.Ticket.services.TicketService;
import com.koda.kodamovie.config.CorsProperties;
import com.koda.kodamovie.exceptions.TicketRuleViolationException;

@WebMvcTest(TicketController.class)
@ActiveProfiles("test")
@EnableConfigurationProperties(CorsProperties.class)
class TicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TicketService service;

    @Test
    void shouldReturnTicketWhenIdExists()
            throws Exception {

        Tickets ticket = new Tickets(
                1L,
                "AURORA",
                new BigDecimal("2000000"),
                500);

        when(service.findById(1L))
                .thenReturn(Optional.of(ticket));

        mockMvc.perform(
                get("/api/tickets/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.eventName").value("AURORA"))
                .andExpect(jsonPath("$.price").value(2000000))
                .andExpect(jsonPath("$.availableStock").value(500));

        verify(service).findById(1L);
    }

    @Test
    void shouldReturn404WhenTicketDoesNotExist()
            throws Exception {

        when(service.findById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(
                get("/api/tickets/999"))
                .andExpect(status().isNotFound());

        verify(service).findById(999L);
    }

    @Test
    void shouldReturn400WhenTicketIdIsInvalid()
            throws Exception {

        mockMvc.perform(
                get("/api/tickets/abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldCreateTicket() throws Exception {

        BigDecimal price = new BigDecimal("2000000");

        Tickets ticket = new Tickets(
                4L,
                "Monitor",
                price,
                500);

        var request = new CreateTicketRequest(
                "Monitor",
                price,
                500);

        when(service.createTicket(request))
                .thenReturn(ticket);

        String requestBody = """
                {
                    "eventName": "Monitor",
                    "price": 2000000,
                    "availableStock": 500
                }
                """;

        mockMvc.perform(
                post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location",
                        "/api/tickets/4"))
                .andExpect(jsonPath("$.id").value(4));

        verify(service).createTicket(request);
    }

    @Test
    void shouldRejectInvalidTicketsRequest()
            throws Exception {

        String requestBody = """
                {
                    "eventName": "",
                    "price": -500,
                    "availableStock": -1
                }
                """;

        mockMvc.perform(
                post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldReturn422WhenBusinessRuleFails() throws Exception {

        BigDecimal price = new BigDecimal("500");

        var request = new CreateTicketRequest(
                "Invalid Tickets",
                price,
                500);

        when(service.createTicket(request))
                .thenThrow(
                        new TicketRuleViolationException(
                                "Minimum Tickets price is IDR 1000"));

        String requestBody = """
                {
                    "eventName": "Invalid Tickets",
                    "price": 500,
                    "availableStock": 500
                }
                """;

        mockMvc.perform(
                post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().is(422))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.detail").value(
                        "Minimum Tickets price is IDR 1000"));

        verify(service).createTicket(request);
    }
}