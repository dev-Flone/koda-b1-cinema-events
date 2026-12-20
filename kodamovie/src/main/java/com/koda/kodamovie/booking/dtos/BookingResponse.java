package com.koda.kodamovie.booking.dtos;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.koda.kodamovie.booking.models.BookingStatus;

public record BookingResponse(
        Long id,
        String bookingCode,
        Long showtimeId,
        BookingStatus status,
        BigDecimal totalAmount,
        Instant expiresAt,
        List<BookingSeatResponse> seats,
        Instant createdAt) {
    public record BookingSeatResponse(
            Long showtimeSeatId,
            Long seatId,
            String seatNumber,
            BigDecimal price) {

    }
}
