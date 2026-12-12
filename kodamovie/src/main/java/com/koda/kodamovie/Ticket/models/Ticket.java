package com.koda.kodamovie.ticket.models;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import com.koda.kodamovie.category.models.Category;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class Ticket {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "ID")
        private long id;

        @NotBlank(message = "Product name is required")
        @Size(max = 120)
        @Column(name = "event_name", nullable = false, length = 120)
        private String eventName;

        @NotNull(message = "Product price is required")
        @DecimalMin("100000.00")
        @Digits(integer = 12, fraction = 2)
        @Column(name = "Price", nullable = false, precision = 14, scale = 2)
        private BigDecimal price;

        @PositiveOrZero
        @Max(1_000_000)
        @Column(name = "available_stock", nullable = false)
        @Min(value = 0, message = "Product stock is required")
        private int availableStock;

        @ManyToMany(fetch = FetchType.LAZY)
        @JoinTable(name = "ticket_category", joinColumns = @JoinColumn(name = "ticket_id"), inverseJoinColumns = @JoinColumn(name = "category_id"))
        private Set<Category> categories = new HashSet<>();

        public Ticket(String eventName, BigDecimal price, int availableStock) {
                updateDetails(eventName, price, availableStock);
        }

        public void updateDetails(String eventName, BigDecimal price, int availableStock) {
                this.eventName = eventName;
                this.price = price;
                this.availableStock = availableStock;
        }

}
