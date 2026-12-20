package com.koda.kodamovie.notification.listeners;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.koda.kodamovie.booking.events.BookingHeldEvent;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class BookingHeldListener {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleBookingHeld(BookingHeldEvent event) {

        log.info(
                "Processing BOOKING_HELD notification: bookingId={}, bookingCode={}", event.bookingId(),
                event.bookingCode());
    }
}
