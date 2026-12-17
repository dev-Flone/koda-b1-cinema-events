package com.koda.kodamovie.showtime.dtos;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.koda.kodamovie.showtime.models.Showtime;

public record ShowtimeResponse(
        Long id,
        Long movieId,
        String movieTitle,
        Long studioId,
        String studioName,
        OffsetDateTime startTime,
        OffsetDateTime endTime,
        BigDecimal ticketPrice,
        int totalSeats) {
    public static ShowtimeResponse from(Showtime showtime, int totalSeats) {

        return new ShowtimeResponse(
                showtime.getId(),
                showtime.getMovie().getId(),
                showtime.getMovie().getName(),
                showtime.getStudio().getId(),
                showtime.getStudio().getName(),
                showtime.getStartTime(),
                showtime.getEndTime(),
                showtime.getTicketPrice(),
                totalSeats);
    }
}
