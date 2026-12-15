package com.koda.kodamovie.movie.dtos.request;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateMovieRequest(

        @NotBlank(message = "Movie name is required") @Size(max = 120) String name,

        @NotEmpty(message = "At least one category is required") Set<@NotNull @Positive Long> categoryIds) {

}
