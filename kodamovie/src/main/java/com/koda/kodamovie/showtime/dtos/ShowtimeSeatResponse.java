package com.koda.kodamovie.showtime.dtos;

import com.koda.kodamovie.showtime.models.ShowtimeSeatStatus;

public record ShowtimeSeatResponse(
        Long id,
        Long showtimeId,
        Long seatId,
        String seatCode,
        ShowtimeSeatStatus status,
        Long version) {

}
