package com.koda.kodamovie.booking.events;

public record BookingHeldEvent(
        Long bookingId,
        String bookingCode) {

}
