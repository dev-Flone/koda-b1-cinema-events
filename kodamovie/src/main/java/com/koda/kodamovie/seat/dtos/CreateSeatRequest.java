package com.koda.kodamovie.seat.dtos;

import jakarta.validation.constraints.NotBlank;

public record CreateSeatRequest(

        @NotBlank String seatNumber,
        @NotBlank String seatType,
        Boolean isAvailable) {

}
