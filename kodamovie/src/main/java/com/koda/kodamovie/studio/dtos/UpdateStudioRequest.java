package com.koda.kodamovie.studio.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdateStudioRequest(
        @NotBlank String name,
        @NotNull @Positive Integer capacity) {

}
