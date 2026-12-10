package com.koda.kodamovie.Ticket.models;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record Tickets(
                @Positive(message = "Product ID must be positive") long id,

                @NotBlank(message = "Product name is required") String eventName,

                @DecimalMin(value = "0.0", inclusive = false) @NotNull(message = "Product price is required") BigDecimal price,

                @Min(value = 0, message = "Product stock is required") int availableStock) {
}
