package com.koda.kodamovie.booking.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import com.koda.kodamovie.auth.models.User;
import com.koda.kodamovie.auth.repositories.UserRepository;
import com.koda.kodamovie.booking.dtos.BookingRequest;
import com.koda.kodamovie.booking.events.BookingHeldEvent;
import com.koda.kodamovie.booking.models.Booking;
import com.koda.kodamovie.booking.repositories.BookingItemRepository;
import com.koda.kodamovie.booking.repositories.BookingRepository;
import com.koda.kodamovie.notification.client.BookingNotificationClient;
import com.koda.kodamovie.notification.dto.NotificationResponse;
import com.koda.kodamovie.seat.model.Seat;
import com.koda.kodamovie.showtime.models.Showtime;
import com.koda.kodamovie.showtime.models.ShowtimeSeat;
import com.koda.kodamovie.showtime.models.ShowtimeSeatStatus;
import com.koda.kodamovie.showtime.repositories.ShowtimeRepository;
import com.koda.kodamovie.showtime.repositories.ShowtimeSeatRepository;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private BookingItemRepository bookingItemRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ShowtimeRepository showtimeRepository;

    @Mock
    private ShowtimeSeatRepository showtimeSeatRepository;

    @Mock
    private BookingNotificationClient notificationClient;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void getNotificationStatusShouldDelegateToNotificationClinet() {

        String eventId = "EVT-42";

        NotificationResponse expectedResponse = mock(NotificationResponse.class);

        when(notificationClient.getNotificationStatus(eventId)).thenReturn(expectedResponse);

        NotificationResponse actualResponse = bookingService.getNotificationStatus(eventId);

        assertSame(expectedResponse, actualResponse);

        verify(notificationClient).getNotificationStatus(eventId);

        verifyNoInteractions(
                bookingRepository,
                bookingItemRepository,
                userRepository,
                showtimeRepository,
                showtimeSeatRepository);
    }

    @Test
    void createShouldPublishBookingHeldEventAfterSavingBookingItems() {

        String email = "test@example.com";

        User user = mock(User.class);
        Showtime showtime = mock(Showtime.class);
        ShowtimeSeat showtimeSeat = mock(ShowtimeSeat.class);
        Seat seat = mock(Seat.class);

        BookingRequest request = new BookingRequest(1L, List.of(10L));

        BigDecimal ticketPrice = new BigDecimal("50000");

        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));

        when(showtimeRepository.findById(1L)).thenReturn(Optional.of(showtime));

        when(showtime.getId()).thenReturn(1L);
        when(showtime.getTicketPrice()).thenReturn(ticketPrice);

        when(showtimeSeatRepository.findAllByIdForUpdate(List.of(10L), 1L)).thenReturn(List.of(showtimeSeat));

        when(showtimeSeat.getStatus()).thenReturn(ShowtimeSeatStatus.AVAILABLE);

        when(showtimeSeat.getId()).thenReturn(10L);
        when(showtimeSeat.getSeat()).thenReturn(seat);

        when(seat.getId()).thenReturn(5L);
        when(seat.getSeatNumber()).thenReturn("A1");

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> {
                    Booking booking = invocation.getArgument(0);
                    booking.setId(101L);
                    booking.setBookingCode("BKG-TEST-101");
                    return booking;
                });

        bookingService.create(email, request);

        ArgumentCaptor<BookingHeldEvent> eventCaptor = ArgumentCaptor.forClass(BookingHeldEvent.class);

        InOrder inOrder = inOrder(bookingItemRepository, eventPublisher);

        inOrder.verify(bookingItemRepository).saveAll(anyList());

        inOrder.verify(eventPublisher).publishEvent(eventCaptor.capture());

        BookingHeldEvent event = eventCaptor.getValue();

        assertEquals(101L, event.bookingId());
        assertEquals("BKG-TEST-101", event.bookingCode());

        verify(showtimeSeat).setStatus(ShowtimeSeatStatus.HELD);
    }

    @Test
    void createShouldNotPublishEventWhenDuplicateSeatIdsProvided() {

        String email = "test@example.com";

        User user = mock(User.class);
        Showtime showtime = mock(Showtime.class);

        BookingRequest request = new BookingRequest(1L, List.of(10L, 10L));

        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));

        when(showtimeRepository.findById(1L)).thenReturn(Optional.of(showtime));

        assertThrows(IllegalArgumentException.class, () -> bookingService.create(email, request));

        verify(bookingRepository, never()).save(any(Booking.class));
        verify(bookingItemRepository, never()).saveAll(anyList());
        verify(eventPublisher, never()).publishEvent(any(BookingHeldEvent.class));
    }

    @Test
    void createShouldNotPublishEventWhenSavingBookingItemsFails() {

        String email = "test@example.com";

        User user = mock(User.class);
        Showtime showtime = mock(Showtime.class);
        ShowtimeSeat showtimeSeat = mock(ShowtimeSeat.class);

        BookingRequest request = new BookingRequest(1L, List.of(10L));

        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));
        when(showtimeRepository.findById(1L)).thenReturn(Optional.of(showtime));

        when(showtime.getTicketPrice()).thenReturn(new BigDecimal("50000"));

        when(showtimeSeatRepository.findAllByIdForUpdate(List.of(10L), 1L)).thenReturn(List.of(showtimeSeat));

        when(showtimeSeat.getStatus()).thenReturn(ShowtimeSeatStatus.AVAILABLE);

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> {
                    Booking booking = invocation.getArgument(0);

                    booking.setId(101L);
                    booking.setBookingCode("BKG-TEST-101");
                    return booking;
                });

        doThrow(
                new IllegalStateException("Database Error")

        ).when(bookingItemRepository).saveAll(anyList());

        assertThrows(IllegalStateException.class, () -> bookingService.create(email, request));

        verify(eventPublisher, never()).publishEvent(any(BookingHeldEvent.class));
    }

}
