package com.koda.kodamovie.studio.controller;

import java.util.List;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodamovie.studio.dtos.CreateStudioRequest;
import com.koda.kodamovie.studio.dtos.StudioResponse;
import com.koda.kodamovie.studio.dtos.UpdateStudioRequest;
import com.koda.kodamovie.studio.service.StudioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class StudioController {

    private final StudioService service;

    @PostMapping("/cinemas/{cinemaId}/studios")
    public ResponseEntity<StudioResponse> create(@PathVariable Long cinemaId,
            @Valid @RequestBody CreateStudioRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(cinemaId, request));
    }

    @GetMapping("/studios")
    public ResponseEntity<Page<StudioResponse>> findStudios(
            @RequestParam(required = false) Long cinemaId,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(service.findStudios(cinemaId, pageable));
    }

    @GetMapping("/cinemas/{cinemaId}/studios/filter")
    public ResponseEntity<List<StudioResponse>> filterStudiosByCapacity(
            @PathVariable Long cinemaId,
            @RequestParam Integer minCapacity) {
        return ResponseEntity.ok(service.filterStudiosByCapacity(cinemaId, minCapacity));
    }

    @GetMapping("/studios/{id}")
    public ResponseEntity<StudioResponse> findStudioById(@PathVariable Long id) {

        return ResponseEntity.ok(service.findStudioById(id));
    }

    @PutMapping("/studios/{id}")
    public ResponseEntity<StudioResponse> update(@PathVariable Long id,
            @Valid @RequestBody UpdateStudioRequest request) {

        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Long id) {

        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
