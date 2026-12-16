package com.koda.kodamovie.seat.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodamovie.common.aspect.TrackExecutionTime;
import com.koda.kodamovie.exceptions.DuplicateSeatException;
import com.koda.kodamovie.seat.dtos.CreateSeatRequest;
import com.koda.kodamovie.seat.dtos.SeatResponse;
import com.koda.kodamovie.seat.model.Seat;
import com.koda.kodamovie.seat.repositories.SeatRepository;
import com.koda.kodamovie.studio.model.Studio;
import com.koda.kodamovie.studio.repositories.StudioRepository;
import com.koda.kodamovie.ticket.exceptions.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;
    private final StudioRepository studioRepository;

    @TrackExecutionTime
    @Transactional
    public SeatResponse create(Long studioId, CreateSeatRequest request) {

        Studio studio = studioRepository.findById(studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Studio not found: " + studioId));

        String normalizedSeatNumber = request.seatNumber().trim().toUpperCase();

        if (seatRepository.existsByStudioIdAndSeatNumberIgnoreCase(studioId, normalizedSeatNumber))
            throw new DuplicateSeatException(
                    "Seat '" + normalizedSeatNumber + "' already exists in studio " + studioId);

        Seat seat = new Seat();

        seat.setSeatNumber(normalizedSeatNumber);
        seat.setSeatType(request.seatType().trim().toUpperCase());
        seat.setIsAvailable(request.isAvailable() != null ? request.isAvailable() : true);
        seat.setStudio(studio);

        try {
            return toResponse(seatRepository.saveAndFlush(seat));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateSeatException(
                    "Seat '" + normalizedSeatNumber + "' already exists in studio " + studioId);
        }
    }

    @TrackExecutionTime
    @Transactional
    public List<SeatResponse> findSeatsByStudio(Long studioId, Boolean availableOnly, String seatType) {

        List<Seat> seats;
        if (Boolean.TRUE.equals(availableOnly)) {
            seats = seatRepository.findByStudioIdAndIsAvailableTrue(studioId);
        } else if (seatType != null && !seatType.isBlank()) {
            seats = seatRepository.findByStudioIdAndSeatTypeIgnoreCase(studioId, seatType);
        } else {
            seats = seatRepository.findByStudioIdOrderBySeatNumberAsc(studioId);
        }

        return seats.stream().map(this::toResponse).toList();
    }

    // Helper
    private SeatResponse toResponse(Seat seat) {
        return new SeatResponse(
                seat.getId(),
                seat.getSeatNumber(),
                seat.getSeatType(),
                seat.getIsAvailable(),
                seat.getStudio().getId());
    }
}
