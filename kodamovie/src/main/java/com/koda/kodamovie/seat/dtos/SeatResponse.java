package com.koda.kodamovie.seat.dtos;

public record SeatResponse(
        Long id,
        String seatNumber,
        String seatType,
        Boolean isAvailable,
        Long studioId) {

}
