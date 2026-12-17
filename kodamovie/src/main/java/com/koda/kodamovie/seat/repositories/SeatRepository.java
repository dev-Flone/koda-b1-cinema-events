package com.koda.kodamovie.seat.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodamovie.seat.model.Seat;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByStudioIdOrderBySeatNumberAsc(Long studioId);

    List<Seat> findByStudioIdAndIsAvailableTrue(Long studioId);

    List<Seat> findByStudioIdAndSeatTypeIgnoreCase(Long studioId, String seatType);

    boolean existsByStudioIdAndSeatNumberIgnoreCase(Long studioId, String seatNumber);

    List<Seat> findByStudio_Id(Long studioId);
}
