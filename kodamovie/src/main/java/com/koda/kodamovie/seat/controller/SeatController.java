package com.koda.kodamovie.seat.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodamovie.seat.dtos.CreateSeatRequest;
import com.koda.kodamovie.seat.dtos.SeatResponse;
import com.koda.kodamovie.seat.service.SeatService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SeatController {

    private final SeatService service;

    @PostMapping("/studios/{studioId}/seats")
    public ResponseEntity<SeatResponse> create(@PathVariable Long studioId,
            @Valid @RequestBody CreateSeatRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(studioId, request));
    }

    @GetMapping("/studio/{studioId}/seats")
    public ResponseEntity<List<SeatResponse>> findSeatsByStudio(
            @PathVariable Long studioId,
            @RequestParam(required = false) Boolean availableOnly,
            @RequestParam(required = false) String seatType) {

        return ResponseEntity.ok(service.findSeatsByStudio(studioId, availableOnly, seatType));
    }
}
