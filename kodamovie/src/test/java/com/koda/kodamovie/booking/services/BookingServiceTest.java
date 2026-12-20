package com.koda.kodamovie.booking.services;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.koda.kodamovie.auth.repositories.UserRepository;
import com.koda.kodamovie.booking.repositories.BookingItemRepository;
import com.koda.kodamovie.booking.repositories.BookingRepository;
import com.koda.kodamovie.notification.client.BookingNotificationClient;
import com.koda.kodamovie.notification.dto.NotificationResponse;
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

}
