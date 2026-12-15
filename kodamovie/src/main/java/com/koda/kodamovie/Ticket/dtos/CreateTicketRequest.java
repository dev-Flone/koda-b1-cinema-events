package com.koda.kodamovie.ticket.dtos;

import java.math.BigDecimal;
import java.util.Set;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateTicketRequest(
        @NotBlank(message = "Event name is required") String eventName,

        @NotNull(message = "Price is required") @DecimalMin(value = "30000.00", inclusive = false) BigDecimal price,

        @Min(value = 50, message = "Minimum stock is 50") int availableStock,

        @NotEmpty(message = "At least one category is required") Set<@NotNull @Positive Long> categoryIds) {
}
