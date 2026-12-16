package com.koda.kodamovie.studio.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodamovie.cinema.model.Cinema;
import com.koda.kodamovie.cinema.repositories.CinemaRepository;
import com.koda.kodamovie.common.aspect.TrackExecutionTime;
import com.koda.kodamovie.studio.dtos.CreateStudioRequest;
import com.koda.kodamovie.studio.dtos.StudioResponse;
import com.koda.kodamovie.studio.dtos.UpdateStudioRequest;
import com.koda.kodamovie.studio.model.Studio;
import com.koda.kodamovie.studio.repositories.StudioRepository;
import com.koda.kodamovie.ticket.exceptions.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudioService {

    private final StudioRepository studioRepository;
    private final CinemaRepository cinemaRepository;

    @TrackExecutionTime
    @Transactional
    public StudioResponse create(Long cinemaId, CreateStudioRequest request) {

        Cinema cinema = cinemaRepository.findById(cinemaId)
                .orElseThrow(() -> new ResourceNotFoundException("Cinema not found: " + cinemaId));

        Studio studio = new Studio();

        studio.setName(request.name());
        studio.setCapacity(request.capacity());
        studio.setCinema(cinema);

        return toResponse(studioRepository.save(studio));
    }

    @TrackExecutionTime
    @Transactional
    public Page<StudioResponse> findStudios(Long cinemaId, Pageable pageable) {

        Page<Studio> page = (cinemaId != null) ? studioRepository.findByCinemaId(cinemaId, pageable)
                : studioRepository.findAll(pageable);

        return page.map(this::toResponse);
    }

    public List<StudioResponse> filterStudiosByCapacity(Long cinemaId, Integer minCapacity) {

        cinemaRepository.findById(cinemaId)
                .orElseThrow(() -> new ResourceNotFoundException("Cinema not found: " + cinemaId));

        return studioRepository.findByCinemaIdAndCapacityGreaterThanEqual(cinemaId, minCapacity)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public StudioResponse findStudioById(Long id) {
        return toResponse(studioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Studio not found: " + id)));
    }

    @TrackExecutionTime
    @Transactional
    public StudioResponse update(Long id, UpdateStudioRequest request) {

        Studio updated = studioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Studio not found: " + id));

        updated.setName(request.name());
        updated.setCapacity(request.capacity());

        return toResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        Studio studio = studioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Studio not found: " + id));

        studioRepository.delete(studio);
    }

    // Helper
    private StudioResponse toResponse(Studio studio) {
        return new StudioResponse(
                studio.getId(),
                studio.getName(),
                studio.getCapacity(),
                studio.getCinema().getId(),
                studio.getCinema().getName());
    }

}