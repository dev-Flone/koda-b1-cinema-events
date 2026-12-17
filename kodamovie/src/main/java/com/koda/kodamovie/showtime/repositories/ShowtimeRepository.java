package com.koda.kodamovie.showtime.repositories;

import java.time.OffsetDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.koda.kodamovie.showtime.models.Showtime;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    // Cek bentrok jadwal pada studio yang sama:
    @Query("""
            SELECT COUNT(s) > 0
            FROM Showtime s
            WHERE s.studio.id = :studioId
                AND s.startTime < :endTime
                AND s.endTime > :startTime
            """)
    boolean existsOverlappingShowtime(
            @Param("studioId") Long studioId,
            @Param("startTime") OffsetDateTime startTime,
            @Param("endTime") OffsetDateTime endTime);

    // Query filtering + Join Fetch
    @Query(value = """
            SELECT s
            FROM Showtime s
            JOIN FETCH s.movie m
            JOIN FETCH s.studio st
            WHERE (:movieId IS NULL OR m.id = :movieId)
                AND (:studioId IS NULL OR st.id = :studioId)
                AND (:fromTime IS NULL OR s.startTime >= :fromTime)
                AND (:toTime IS NULL OR s.startTime <= :toTime)
            """, countQuery = """
            SELECT COUNT(s)
            FROM Showtime s
            WHERE (:movieId IS NULL OR s.movie.id = :momvieId)
                AND (:studioId IS NULL OR s.studio.id = :studioId)
                AND (:fromTime IS NULL OR s.startTime >= :fromTime)
                AND (:toTime IS NULL OR s.startTime <= :toTime)
            """)
    Page<Showtime> findFilteredShowtimes(
            @Param("movieId") Long movieId,
            @Param("studioId") Long studioId,
            @Param("fromTime") OffsetDateTime fromTime,
            @Param("toTime") OffsetDateTime toTime,
            Pageable pageable);
}
