package com.koda.kodamovie.booking.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.koda.kodamovie.booking.models.Booking;

import jakarta.persistence.LockModeType;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingCode(String bookingCode);

    Optional<Booking> findAllByBookingCodeAndUser_Id(
            String bookingCode,
            Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT b FROM Booking b
                WHERE b.bookingCode = :bookingCode
                AND b.user.id = :userId
            """)
    Optional<Booking> findByBookingCodeAndUserIdForUpdate(
            @Param("bookingCode") String bookingCode,
            @Param("userId") Long userId);
}
