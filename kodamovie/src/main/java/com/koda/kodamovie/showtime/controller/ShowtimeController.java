package com.koda.kodamovie.showtime.controller;

import java.time.OffsetDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodamovie.showtime.dtos.CreateShowtimeRequest;
import com.koda.kodamovie.showtime.dtos.ShowtimeResponse;
import com.koda.kodamovie.showtime.dtos.ShowtimeSeatResponse;
import com.koda.kodamovie.showtime.models.ShowtimeSeatStatus;
import com.koda.kodamovie.showtime.services.ShowtimeService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/showtime")
@RequiredArgsConstructor
public class ShowtimeController {

    private final ShowtimeService showtimeService;

    @PostMapping
    public ResponseEntity<ShowtimeResponse> create(@Valid @RequestBody CreateShowtimeRequest request) {

        ShowtimeResponse created = showtimeService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<Page<ShowtimeResponse>> getShowtimes(
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) Long studioId,
            @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime fromTime,
            @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime toTime,
            @PageableDefault(size = 10, sort = "startTime") Pageable pageable) {
        return ResponseEntity.ok(showtimeService.getShowtimes(movieId, studioId, fromTime, toTime, pageable));
    }

    @GetMapping("/{showtimeId}")
    public ResponseEntity<ShowtimeResponse> getShowtimeById(@PathVariable long showtimeId) {

        return ResponseEntity.ok(showtimeService.getShowtimeById(showtimeId));
    }

    @GetMapping("/{showtimeId}/seats")
    public ResponseEntity<Page<ShowtimeSeatResponse>> getShowtimeSeats(
            @PathVariable Long showtimeId,
            @RequestParam(required = false) ShowtimeSeatStatus status,
            @PageableDefault(size = 50) Pageable pageable) {

        return ResponseEntity.ok(showtimeService.getShowtimeSeats(showtimeId, status, pageable));
    }
}
