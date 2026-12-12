package com.koda.kodamovie.ticket.dtos;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateTicketRequest(
                @NotBlank(message = "Event name is required") String eventName,

                @NotNull(message = "Price is required") @DecimalMin(value = "0.0", inclusive = false) BigDecimal price,

                @Min(value = 50, message = "Minimum stock is 50") int availableStock) {

}
