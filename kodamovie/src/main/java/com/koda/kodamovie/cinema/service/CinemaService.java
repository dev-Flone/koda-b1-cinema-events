package com.koda.kodamovie.cinema.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodamovie.cinema.dtos.CinemaResponse;
import com.koda.kodamovie.cinema.dtos.CreateCinemaRequest;
import com.koda.kodamovie.cinema.dtos.UpdateCinemaRequest;
import com.koda.kodamovie.cinema.model.Cinema;
import com.koda.kodamovie.cinema.repositories.CinemaRepository;
import com.koda.kodamovie.common.aspect.TrackExecutionTime;
import com.koda.kodamovie.ticket.exceptions.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CinemaService {

    private final CinemaRepository repository;

    @TrackExecutionTime
    @Transactional
    public CinemaResponse create(CreateCinemaRequest request) {

        Cinema cinema = new Cinema();
        cinema.setName(request.name());
        cinema.setCity(request.city());
        cinema.setAddress(request.address());

        return toResponse(repository.save(cinema));
    }

    @TrackExecutionTime
    @Transactional
    public Page<CinemaResponse> findCinemas(String city, Pageable pageable) {

        Page<Cinema> page = (city != null && !city.isBlank())
                ? repository.findByCityContainingIgnoreCase(city.trim(), pageable)
                : repository.findAll(pageable);

        return page.map(this::toResponse);
    }

    @TrackExecutionTime
    @Transactional
    public CinemaResponse findCinemaById(Long id) {

        return toResponse(findCinemaOrThrow(id));
    }

    @TrackExecutionTime
    @Transactional
    public CinemaResponse update(Long id, UpdateCinemaRequest request) {
        Cinema cinema = findCinemaOrThrow(id);

        cinema.setName(request.name());
        cinema.setCity(request.city());
        cinema.setAddress(request.address());

        return toResponse(cinema);
    }

    @TrackExecutionTime
    @Transactional
    public void delete(Long id) {
        Cinema cinema = findCinemaOrThrow(id);

        repository.delete(cinema);
    }

    // Helper
    private Cinema findCinemaOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Cinema not found: " + id));
    }

    private CinemaResponse toResponse(Cinema cinema) {
        return new CinemaResponse(cinema.getId(), cinema.getName(), cinema.getCity(), cinema.getAddress());
    }
}
