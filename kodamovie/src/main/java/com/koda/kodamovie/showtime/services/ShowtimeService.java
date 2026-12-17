package com.koda.kodamovie.showtime.services;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.koda.kodamovie.common.aspect.TrackExecutionTime;
import com.koda.kodamovie.movie.model.Movie;
import com.koda.kodamovie.movie.repository.MovieRepository;
import com.koda.kodamovie.seat.model.Seat;
import com.koda.kodamovie.seat.repositories.SeatRepository;
import com.koda.kodamovie.showtime.dtos.CreateShowtimeRequest;
import com.koda.kodamovie.showtime.dtos.ShowtimeResponse;
import com.koda.kodamovie.showtime.dtos.ShowtimeSeatResponse;
import com.koda.kodamovie.showtime.models.ShowtimeSeat;
import com.koda.kodamovie.showtime.models.Showtime;
import com.koda.kodamovie.showtime.models.ShowtimeSeatStatus;
import com.koda.kodamovie.showtime.repositories.ShowtimeRepository;
import com.koda.kodamovie.showtime.repositories.ShowtimeSeatRepository;
import com.koda.kodamovie.studio.model.Studio;
import com.koda.kodamovie.studio.repositories.StudioRepository;
import com.koda.kodamovie.ticket.exceptions.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ShowtimeService {

    private static final Set<String> ALLOWED_SHOWTIME_SORTS = Set.of(
            "startTime",
            "endTime",
            "ticketPrice",
            "id");

    private final ShowtimeRepository showtimeRepository;
    private final ShowtimeSeatRepository showtimeSeatRepository;
    private final MovieRepository movieRepository;
    private final StudioRepository studioRepository;
    private final SeatRepository seatRepository;

    @TrackExecutionTime
    @Transactional
    public ShowtimeResponse create(CreateShowtimeRequest request) {
        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));

        Studio studio = studioRepository.findById(request.studioId())
                .orElseThrow(() -> new ResourceNotFoundException("Studio not found"));

        OffsetDateTime starTime = request.startTime();
        OffsetDateTime endTime = starTime.plusMinutes(movie.getDurationMinutes());

        if (!endTime.isAfter(starTime))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duration is not valid");

        boolean overlapping = showtimeRepository.existsOverlappingShowtime(studio.getId(), starTime, endTime);

        if (overlapping)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Overlapping schedule " + studio.getId());

        List<Seat> studioSeats = seatRepository.findByStudioIdOrderBySeatNumberAsc(studio.getId());

        if (studioSeats.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Studio " + studio.getId() + " didnt have unregistered seats");

        Showtime showtime = new Showtime(
                movie,
                studio,
                starTime,
                endTime,
                request.ticketPrice());

        Showtime savedShowtime = showtimeRepository.save(showtime);

        List<ShowtimeSeat> showTimeSeats = studioSeats.stream()
                .map(seat -> new ShowtimeSeat(savedShowtime, seat, ShowtimeSeatStatus.AVAILABLE))
                .toList();

        showtimeSeatRepository.saveAll(showTimeSeats);

        return ShowtimeResponse.from(savedShowtime, showTimeSeats.size());

    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public Page<ShowtimeResponse> getShowtimes(
            Long movieId,
            Long studioId,
            OffsetDateTime fromTime,
            OffsetDateTime toTime,
            Pageable pageable) {
        Pageable safepageable = sanitizeSort(pageable, ALLOWED_SHOWTIME_SORTS, "startTime");

        Page<Showtime> page = showtimeRepository.findFilteredShowtimes(movieId, studioId, fromTime, toTime,
                safepageable);

        return page.map(s -> ShowtimeResponse.from(s, 0));

    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public ShowtimeResponse getShowtimeById(Long showtimeId) {
        Showtime showtime = showtimeRepository.findById(showtimeId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Showtime not found with ID: " + showtimeId));

        return ShowtimeResponse.from(showtime, 0);
    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public Page<ShowtimeSeatResponse> getShowtimeSeats(Long showtimeId, ShowtimeSeatStatus status, Pageable pageable) {
        if (!showtimeRepository.existsById(showtimeId))
            throw new ResourceNotFoundException("Showtime not found");

        Pageable safePageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.ASC, "seat.seatNumber"));

        return showtimeSeatRepository.findSeatsByShowtime(showtimeId, status, safePageable);
    }

    private Pageable sanitizeSort(Pageable pageable, Set<String> allowedFields, String defaultField) {
        Sort mappedSort = Sort.unsorted();

        for (Sort.Order order : pageable.getSort()) {
            if (allowedFields.contains(order.getProperty())) {
                mappedSort = mappedSort.and(Sort.by(order.getDirection(), order.getProperty()));
            }
        }
        if (mappedSort.isUnsorted()) {
            mappedSort = Sort.by(Sort.Direction.ASC, defaultField);
        }

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), mappedSort);
    }
}
