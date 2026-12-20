package com.koda.kodamovie.showtime.dtos;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

public record CreateShowtimeRequest(

                @NotNull(message = "movieId is required") Long movieId,

                @NotNull(message = "studioId is required") Long studioId,

                @NotNull(message = "startTime is required") @Future(message = "startTime must be in future") OffsetDateTime startTime,

                @NotNull(message = "ticketPrice is required") @DecimalMin(value = "0.0", inclusive = true, message = "ticketPrice cannot be negative") BigDecimal ticketPrice) {

}
