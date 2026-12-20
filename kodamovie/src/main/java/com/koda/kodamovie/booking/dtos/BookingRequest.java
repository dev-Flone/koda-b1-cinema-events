package com.koda.kodamovie.booking.dtos;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BookingRequest(

        @NotNull(message = "showtimeId is required") @Positive(message = "showtimeId cannot be negative") Long showtimeId,

        @NotEmpty(message = "seatIds is required") List<@NotNull @Positive Long> seatIds) {

}
