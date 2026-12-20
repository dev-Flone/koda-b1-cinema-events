package com.koda.kodamovie.booking.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.koda.kodamovie.booking.dtos.BookingRequest;
import com.koda.kodamovie.booking.dtos.BookingResponse;
import com.koda.kodamovie.booking.services.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(
            @AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt,
            @Valid @RequestBody BookingRequest request) {

        if (jwt == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing JWT principal");

        String email = jwt.getClaimAsString("email");
        String lookupKey = (email != null && !email.isBlank()) ? email : jwt.getSubject();

        if (lookupKey == null || lookupKey.isBlank())
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token missing email and subject");

        return service.create(lookupKey, request);
    }

    @GetMapping("/{bookingCode}")
    public BookingResponse getBookingDetail(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String bookingCode) {

        return service.getBookingDetail(jwt.getSubject(), bookingCode);
    }

    @DeleteMapping("/{bookingCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelBooking(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String bookingCode) {

        service.cancelBooking(jwt.getSubject(), bookingCode);
    }

    @PostMapping("/{bookingCode}/confirm")
    @ResponseStatus
    public void confirm(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String bookingCode) {

        service.confirmBooking(jwt.getSubject(), bookingCode);
    }

}
