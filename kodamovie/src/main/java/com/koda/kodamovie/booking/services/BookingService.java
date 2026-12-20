package com.koda.kodamovie.booking.services;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodamovie.auth.models.User;
import com.koda.kodamovie.auth.repositories.UserRepository;
import com.koda.kodamovie.booking.dtos.BookingRequest;
import com.koda.kodamovie.booking.dtos.BookingResponse;
import com.koda.kodamovie.booking.events.BookingHeldEvent;
import com.koda.kodamovie.booking.models.Booking;
import com.koda.kodamovie.booking.models.BookingItem;
import com.koda.kodamovie.booking.models.BookingStatus;
import com.koda.kodamovie.booking.repositories.BookingItemRepository;
import com.koda.kodamovie.booking.repositories.BookingRepository;
import com.koda.kodamovie.common.aspect.TrackExecutionTime;
import com.koda.kodamovie.notification.client.BookingNotificationClient;
import com.koda.kodamovie.notification.dto.NotificationResponse;
import com.koda.kodamovie.showtime.models.Showtime;
import com.koda.kodamovie.showtime.models.ShowtimeSeat;
import com.koda.kodamovie.showtime.models.ShowtimeSeatStatus;
import com.koda.kodamovie.showtime.repositories.ShowtimeRepository;
import com.koda.kodamovie.showtime.repositories.ShowtimeSeatRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingService {

        private final BookingRepository bookingRepository;
        private final BookingItemRepository bookingItemRepository;
        private final UserRepository userRepository;
        private final ShowtimeRepository showtimeRepository;
        private final ShowtimeSeatRepository showtimeSeatRepository;
        private final BookingNotificationClient notificationClient;
        private final ApplicationEventPublisher eventPublisher;

        @Transactional
        @TrackExecutionTime
        public BookingResponse create(String email, BookingRequest request) {

                User user = userRepository.findByEmailIgnoreCase(email)
                                .orElseThrow(() -> new EntityNotFoundException("User not found"));

                Showtime showtime = showtimeRepository.findById(request.showtimeId())
                                .orElseThrow(() -> new EntityNotFoundException("Showtime not found"));

                List<Long> seatIds = request.seatIds().stream()
                                .distinct()
                                .sorted()
                                .toList();

                if (seatIds.size() != request.seatIds().size())
                        throw new IllegalArgumentException("Duplicate seat IDs are not allowed");

                List<ShowtimeSeat> seats = showtimeSeatRepository.findAllByIdForUpdate(seatIds, request.showtimeId());

                if (seats.size() != seatIds.size())
                        throw new EntityNotFoundException("One or more seats were not found");

                boolean unavailable = seats.stream().anyMatch(seat -> seat.getStatus() != ShowtimeSeatStatus.AVAILABLE);

                if (unavailable)
                        throw new IllegalStateException("One or more seats are not available");

                BigDecimal ticketPrice = showtime.getTicketPrice();

                BigDecimal totalAmount = ticketPrice.multiply(BigDecimal.valueOf(seats.size()));

                Instant expiresAt = Instant.now().plus(15, ChronoUnit.MINUTES);

                Booking booking = new Booking(
                                user,
                                showtime,
                                totalAmount,
                                expiresAt);

                Booking savedBooking = bookingRepository.save(booking);

                List<BookingItem> bookingItems = seats.stream()
                                .map(seat -> {
                                        seat.setStatus(ShowtimeSeatStatus.HELD);

                                        return new BookingItem(
                                                        savedBooking,
                                                        seat,
                                                        ticketPrice);
                                }).toList();

                bookingItemRepository.saveAll(bookingItems);

                eventPublisher.publishEvent(
                                new BookingHeldEvent(
                                                savedBooking.getId(),
                                                savedBooking.getBookingCode()));

                return new BookingResponse(
                                savedBooking.getId(),
                                savedBooking.getBookingCode(),
                                showtime.getId(),
                                savedBooking.getStatus(),
                                savedBooking.getTotalAmount(),
                                savedBooking.getExpiresAt(),
                                seats.stream()
                                                .map(seat -> new BookingResponse.BookingSeatResponse(
                                                                seat.getId(),
                                                                seat.getSeat().getId(),
                                                                seat.getSeat().getSeatNumber(),
                                                                ticketPrice))
                                                .toList(),
                                savedBooking.getCreatedAt());

        }

        @TrackExecutionTime
        @Transactional(readOnly = true)
        public BookingResponse getBookingDetail(String email, String bookingCode) {

                User user = userRepository.findByEmailIgnoreCase(email)
                                .orElseThrow(() -> new EntityNotFoundException("User not found"));

                Booking booking = bookingRepository.findAllByBookingCodeAndUser_Id(bookingCode, user.getId())
                                .orElseThrow(() -> new EntityNotFoundException("Booking not found"));

                List<BookingItem> bookingItems = bookingItemRepository.findAllByBookingId(booking.getId());

                List<BookingResponse.BookingSeatResponse> seats = bookingItems
                                .stream()
                                .map(item -> {
                                        ShowtimeSeat showtimeSeat = item.getShowtimeSeat();

                                        return new BookingResponse.BookingSeatResponse(
                                                        showtimeSeat.getId(),
                                                        showtimeSeat.getSeat().getId(),
                                                        showtimeSeat.getSeat().getSeatNumber(),
                                                        item.getUnitPrice());
                                })
                                .toList();

                return new BookingResponse(
                                booking.getId(),
                                booking.getBookingCode(),
                                booking.getShowtime().getId(),
                                booking.getStatus(),
                                booking.getTotalAmount(),
                                booking.getExpiresAt(),
                                seats,
                                booking.getCreatedAt());
        }

        @TrackExecutionTime
        @Transactional
        public void cancelBooking(String email, String bookingCode) {

                User user = userRepository.findByEmailIgnoreCase(email)
                                .orElseThrow(() -> new EntityNotFoundException("User not found"));

                Booking booking = bookingRepository.findByBookingCodeAndUserIdForUpdate(bookingCode, user.getId())
                                .orElseThrow(() -> new EntityNotFoundException("Booking not found"));

                if (booking.getStatus() != BookingStatus.PENDING_PAYMENT)
                        throw new IllegalStateException("Only pending payment booking can be cancelled");

                List<BookingItem> bookingItems = bookingItemRepository
                                .findAllByBookingIdAndShowtimeSeat(booking.getId());

                if (bookingItems.isEmpty())
                        throw new IllegalStateException("Booking has no seat");

                List<Long> showtimeSeatIds = bookingItems.stream()
                                .map(item -> item.getShowtimeSeat().getId())
                                .distinct()
                                .toList();

                List<ShowtimeSeat> showtimeSeats = showtimeSeatRepository.findAllByIdForUpdate(showtimeSeatIds,
                                booking.getShowtime().getId());

                if (showtimeSeats.size() != showtimeSeatIds.size())
                        throw new IllegalStateException("Some booking seats could not be found");

                for (ShowtimeSeat showtimeSeat : showtimeSeats) {
                        if (showtimeSeat.getStatus() != ShowtimeSeatStatus.HELD)
                                throw new IllegalStateException("Booking seat is not in HELD status");

                        showtimeSeat.setStatus(ShowtimeSeatStatus.AVAILABLE);
                }

                booking.setStatus(BookingStatus.CANCELLED);
        }

        @TrackExecutionTime
        @Transactional
        public void confirmBooking(String email, String bookingCode) {

                User user = userRepository.findByEmailIgnoreCase(email)
                                .orElseThrow(() -> new EntityNotFoundException("User not found"));

                Booking booking = bookingRepository.findByBookingCodeAndUserIdForUpdate(bookingCode, user.getId())
                                .orElseThrow(() -> new EntityNotFoundException("Booking not found"));

                if (booking.getStatus() != BookingStatus.PENDING_PAYMENT)
                        throw new IllegalStateException("Only pending payment bookings can be confirmed");

                if (booking.getExpiresAt().isBefore(Instant.now()))
                        throw new IllegalStateException("Booking has expired");

                List<BookingItem> bookingItems = bookingItemRepository
                                .findAllByBookingIdAndShowtimeSeat(booking.getId());

                if (bookingItems.isEmpty())
                        throw new IllegalStateException("Booking has no seats");

                List<Long> showtimeSeatIds = bookingItems.stream()
                                .map(item -> item.getShowtimeSeat().getId())
                                .distinct()
                                .toList();

                List<ShowtimeSeat> showtimeSeats = showtimeSeatRepository.findAllByIdForUpdate(showtimeSeatIds,
                                booking.getShowtime().getId());

                if (showtimeSeats.size() != showtimeSeatIds.size())
                        throw new IllegalStateException("Some booking seats count not be found");

                for (ShowtimeSeat showtimeSeat : showtimeSeats) {
                        if (showtimeSeat.getStatus() != ShowtimeSeatStatus.HELD) {
                                throw new IllegalStateException("Booking seat is not in HELD status");
                        }

                        showtimeSeat.setStatus(ShowtimeSeatStatus.BOOKED);
                }

                booking.setStatus(BookingStatus.CONFIRMED);
        }

        public NotificationResponse getNotificationStatus(String eventId) {
                return notificationClient.getNotificationStatus(eventId);
        }

}
