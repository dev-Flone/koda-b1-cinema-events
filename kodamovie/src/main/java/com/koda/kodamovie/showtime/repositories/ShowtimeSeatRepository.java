package com.koda.kodamovie.showtime.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.koda.kodamovie.showtime.dtos.ShowtimeSeatResponse;
import com.koda.kodamovie.showtime.models.ShowtimeSeat;
import com.koda.kodamovie.showtime.models.ShowtimeSeatStatus;

import jakarta.persistence.LockModeType;

public interface ShowtimeSeatRepository extends JpaRepository<ShowtimeSeat, Long> {

    // DTO projection
    @Query(value = """
            SELECT new com.koda.kodamovie.showtime.dtos.ShowtimeSeatResponse(
                ss.id,
                ss.showtime.id,
                s.id,
                s.seatNumber,
                ss.status,
                ss.version
            )
            FROM ShowtimeSeat ss
            JOIN ss.seat s
            WHERE ss.showtime.id = :showtimeId
                AND (:status IS NULL OR ss.status = :status)
            """, countQuery = """
            SELECT COUNT(ss)
            FROM ShowtimeSeat ss
            WHERE ss.showtime.id = :showtimeId
                AND (:status IS NULL OR ss.status = :status)
            """)
    Page<ShowtimeSeatResponse> findSeatsByShowtime(
            @Param("showtimeId") Long showtimeId,
            @Param("status") ShowtimeSeatStatus status,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT ss
                FROM ShowtimeSeat ss
                WHERE ss.id IN :seatIds
                    AND ss.showtime.id = :showtimeId
                ORDER BY ss.id
            """)
    List<ShowtimeSeat> findAllByIdForUpdate(
            @Param("seatIds") List<Long> seatIds,
            @Param("showtimeId") Long showtimeId);
}
