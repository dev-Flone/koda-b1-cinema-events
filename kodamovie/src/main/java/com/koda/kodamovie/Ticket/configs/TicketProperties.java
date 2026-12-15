package com.koda.kodamovie.ticket.configs;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@ConfigurationProperties(prefix = "kodamovie.ticket")
public record TicketProperties(

                @NotNull @DecimalMin("30000.00") BigDecimal minPrice,
                @Min(10) @Max(100) int maxPageSize) {
}
