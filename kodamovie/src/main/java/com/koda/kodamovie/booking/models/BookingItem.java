package com.koda.kodamovie.booking.models;

import java.math.BigDecimal;

import com.koda.kodamovie.showtime.models.ShowtimeSeat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "booking_items", indexes = {
        @Index(name = "idx_booking_item_booking", columnList = "booking_id"),
        @Index(name = "idx_booking_item_showtime_seat", columnList = "showtime_seat_id")
})
@Getter
@Setter
@NoArgsConstructor
public class BookingItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "showtime_seat_id", nullable = false)
    private ShowtimeSeat showtimeSeat;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    public BookingItem(Booking booking, ShowtimeSeat showtimeSeat, BigDecimal unitPrice) {
        this.booking = booking;
        this.showtimeSeat = showtimeSeat;
        this.unitPrice = unitPrice;
    }
}
