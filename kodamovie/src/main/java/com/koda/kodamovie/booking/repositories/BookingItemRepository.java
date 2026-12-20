package com.koda.kodamovie.booking.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.koda.kodamovie.booking.models.BookingItem;

public interface BookingItemRepository extends JpaRepository<BookingItem, Long> {

    List<BookingItem> findAllByBookingId(Long bookingId);

    @Query("""
                SELECT bi FROM BookingItem bi
                JOIN FETCH bi.showtimeSeat ss
                WHERE bi.booking.id = :bookingId
            """)
    List<BookingItem> findAllByBookingIdAndShowtimeSeat(
            @Param("bookingId") Long bookingId);
}
