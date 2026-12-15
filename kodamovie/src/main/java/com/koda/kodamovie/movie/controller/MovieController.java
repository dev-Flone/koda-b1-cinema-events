package com.koda.kodamovie.movie.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodamovie.movie.dtos.request.CreateMovieRequest;
import com.koda.kodamovie.movie.dtos.request.UpdateMovieRequest;
import com.koda.kodamovie.movie.dtos.response.MoviePageResponse;
import com.koda.kodamovie.movie.dtos.response.MovieResponse;
import com.koda.kodamovie.movie.exceptions.MovieNotFoundException;
import com.koda.kodamovie.movie.service.MovieService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
@Validated
public class MovieController {

    private final MovieService service;

    // Find By Id
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> findById(@PathVariable long id) {

        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }

    // Find Page
    @GetMapping
    public ResponseEntity<MoviePageResponse> findPage(
            @RequestParam(defaultValue = "0") @PositiveOrZero long afterId,

            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        var response = service.findPage(afterId, size);

        return ResponseEntity.ok(response);
    }

    // Create
    @PostMapping
    public ResponseEntity<MovieResponse> create(@Valid @RequestBody CreateMovieRequest request) {

        var movie = service.create(request.name(), request.categoryIds());

        URI location = URI.create("/api/movies/" + movie.id());

        return ResponseEntity.created(location).body(movie);
    }

    // Update
    @PutMapping("/{id}")
    public ResponseEntity<MovieResponse> update(@PathVariable long id, @Valid @RequestBody UpdateMovieRequest request) {

        var movie = service.update(id, request.name(), request.categoryIds());

        return movie.map(ResponseEntity::ok).orElseThrow(() -> new MovieNotFoundException(id));
    }

    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {

        boolean deleted = service.delete(id);

        if (!deleted)
            throw new MovieNotFoundException(id);

        return ResponseEntity.noContent().build();
    }

}
