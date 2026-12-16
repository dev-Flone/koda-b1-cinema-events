package com.koda.kodamovie.cinema.dtos;

import jakarta.validation.constraints.NotBlank;

public record UpdateCinemaRequest(

        @NotBlank String name,
        @NotBlank String city,
        String address) {

}
