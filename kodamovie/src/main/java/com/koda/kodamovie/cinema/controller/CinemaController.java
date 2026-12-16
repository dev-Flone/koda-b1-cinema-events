package com.koda.kodamovie.cinema.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodamovie.cinema.dtos.CinemaResponse;
import com.koda.kodamovie.cinema.dtos.CreateCinemaRequest;
import com.koda.kodamovie.cinema.dtos.UpdateCinemaRequest;
import com.koda.kodamovie.cinema.service.CinemaService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cinemas")
@RequiredArgsConstructor
public class CinemaController {

    private final CinemaService service;

    @PostMapping
    public ResponseEntity<CinemaResponse> create(@Valid @RequestBody CreateCinemaRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<Page<CinemaResponse>> findCinema(
            @RequestParam(required = false) String city,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(service.findCinemas(city, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CinemaResponse> findCinemaById(@PathVariable Long id) {

        return ResponseEntity.ok(service.findCinemaById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CinemaResponse> update(@PathVariable Long id,
            @Valid @RequestBody UpdateCinemaRequest request) {

        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Long id) {

        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
